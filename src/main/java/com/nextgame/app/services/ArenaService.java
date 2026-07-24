package com.nextgame.app.services;

import com.nextgame.app.dtos.ArenaDto.*;
import com.nextgame.app.entities.Arena;
import com.nextgame.app.entities.Court;
import com.nextgame.app.entities.User;
import com.nextgame.app.exceptions.BadRequestException;
import com.nextgame.app.exceptions.ForbiddenException;
import com.nextgame.app.exceptions.ResourceNotFoundException;
import com.nextgame.app.repositories.ArenaRepository;
import com.nextgame.app.repositories.CourtRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArenaService {

    private final ArenaRepository arenaRepository;
    private final CourtRepository courtRepository;

    @Transactional
    public ArenaResponse create(ArenaRequest req, User owner) {
        Arena arena = Arena.builder()
                .ownerId(owner.getId())
                .name(req.getName())
                .description(req.getDescription())
                .address(req.getAddress())
                .city(req.getCity() != null ? req.getCity() : "Cametá")
                .phone(req.getPhone())
                .status(Arena.Status.PENDING)
                .paymentMethods(req.getPaymentMethods() != null ? req.getPaymentMethods() : List.of("pix"))
                .opensAt(req.getOpensAt() != null ? req.getOpensAt() : java.time.LocalTime.of(6, 0))
                .closesAt(req.getClosesAt() != null ? req.getClosesAt() : java.time.LocalTime.of(23, 0))
                .imagePaths(req.getImagePaths() != null ? req.getImagePaths() : List.of())
                .build();

        arena = arenaRepository.save(arena);
        return ArenaResponse.from(arena);
    }

    @Transactional(readOnly = true)
    public List<ArenaResponse> findMine(UUID ownerId) {
        return arenaRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(ArenaResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public ArenaResponse update(UUID id, ArenaRequest req, User requester) {
        Arena arena = getOrThrow(id);
        assertOwnerOrAdmin(arena, requester);

        arena.setName(req.getName());
        arena.setDescription(req.getDescription());
        arena.setAddress(req.getAddress());
        if (req.getCity() != null) arena.setCity(req.getCity());
        arena.setPhone(req.getPhone());
        if (req.getPaymentMethods() != null) arena.setPaymentMethods(req.getPaymentMethods());
        if (req.getOpensAt() != null) arena.setOpensAt(req.getOpensAt());
        if (req.getClosesAt() != null) arena.setClosesAt(req.getClosesAt());
        if (req.getImagePaths() != null) arena.setImagePaths(req.getImagePaths());

        return ArenaResponse.from(arenaRepository.save(arena));
    }

    @Transactional
    public void delete(UUID id, User requester) {
        Arena arena = getOrThrow(id);
        assertOwnerOrAdmin(arena, requester);
        courtRepository.deleteByArenaId(id);
        arenaRepository.delete(arena);
    }

    @Transactional(readOnly = true)
    public Arena getOrThrow(UUID id) {
        return arenaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Arena não encontrada"));
    }

    // ── Público ──────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<ArenaResponse> searchPublic(String q, String sport) {
        List<Arena> arenas = arenaRepository.searchApproved(q != null && !q.isBlank() ? q : null);

        return arenas.stream()
                .map(a -> enrichWithCourts(a, sport))
                .filter(r -> sport == null || sport.isBlank() || (r.getSports() != null && r.getSports().contains(sport)))
                .collect(Collectors.toList());
    }

    /** Variante paginada — usada quando o front pede ?page= explicitamente. */
    @Transactional(readOnly = true)
    public com.nextgame.app.dtos.PageResponse<ArenaResponse> searchPublicPaged(String q, org.springframework.data.domain.Pageable pageable) {
        var page = arenaRepository.searchApprovedPage(q != null && !q.isBlank() ? q : null, pageable);
        return com.nextgame.app.dtos.PageResponse.from(page, a -> enrichWithCourts(a, null));
    }

    @Transactional(readOnly = true)
    public ArenaResponse getPublicDetail(UUID id) {
        Arena arena = arenaRepository.findById(id)
                .filter(a -> a.getStatus() == Arena.Status.APPROVED)
                .orElseThrow(() -> new ResourceNotFoundException("Arena não encontrada"));
        return enrichWithCourts(arena, null);
    }

    private ArenaResponse enrichWithCourts(Arena arena, String ignoredSportFilter) {
        List<Court> courts = courtRepository.findByArenaIdAndActiveTrueOrderByName(arena.getId());

        List<String> sports = courts.stream()
                .map(c -> c.getSportType().name().toLowerCase())
                .distinct()
                .collect(Collectors.toList());

        Double minPrice = courts.stream()
                .map(Court::getPricePerHour)
                .min(Comparator.naturalOrder())
                .map(BigDecimal::doubleValue)
                .orElse(null);

        ArenaResponse response = ArenaResponse.from(arena);
        response.setSports(sports);
        response.setMinPrice(minPrice);
        response.setCourtCount(courts.size());
        return response;
    }

    // ── Helpers de autorização ──────────────────────────────

    private void assertOwnerOrAdmin(Arena arena, User requester) {
        boolean isOwner = arena.getOwnerId().equals(requester.getId());
        boolean isAdmin = requester.getRole() == User.Role.SUPER_ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("Você não tem permissão sobre esta arena");
        }
    }
}
