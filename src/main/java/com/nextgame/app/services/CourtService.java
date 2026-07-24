package com.nextgame.app.services;

import com.nextgame.app.dtos.CourtDto.*;
import com.nextgame.app.entities.Arena;
import com.nextgame.app.entities.Court;
import com.nextgame.app.entities.User;
import com.nextgame.app.exceptions.ForbiddenException;
import com.nextgame.app.exceptions.ResourceNotFoundException;
import com.nextgame.app.repositories.CourtRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourtService {

    private final CourtRepository courtRepository;
    private final ArenaService arenaService;

    @Transactional
    public CourtResponse create(UUID arenaId, CourtRequest req, User requester) {
        Arena arena = arenaService.getOrThrow(arenaId);
        assertOwnerOrAdmin(arena, requester);

        Court court = Court.builder()
                .arenaId(arenaId)
                .name(req.getName())
                .sportType(req.getSportType())
                .surfaceType(req.getSurfaceType())
                .pricePerHour(req.getPricePerHour())
                .capacity(req.getCapacity() != null ? req.getCapacity() : 10)
                .imagePaths(req.getImagePaths() != null ? req.getImagePaths() : java.util.List.of())
                .active(true)
                .build();

        return CourtResponse.from(courtRepository.save(court));
    }

    @Transactional(readOnly = true)
    public List<CourtResponse> findByArena(UUID arenaId) {
        return courtRepository.findByArenaIdOrderByName(arenaId).stream()
                .map(CourtResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public CourtResponse update(UUID id, CourtRequest req, User requester) {
        Court court = getOrThrow(id);
        Arena arena = arenaService.getOrThrow(court.getArenaId());
        assertOwnerOrAdmin(arena, requester);

        court.setName(req.getName());
        court.setSportType(req.getSportType());
        court.setSurfaceType(req.getSurfaceType());
        court.setPricePerHour(req.getPricePerHour());
        if (req.getCapacity() != null) court.setCapacity(req.getCapacity());
        if (req.getImagePaths() != null) court.setImagePaths(req.getImagePaths());

        return CourtResponse.from(courtRepository.save(court));
    }

    @Transactional
    public void delete(UUID id, User requester) {
        Court court = getOrThrow(id);
        Arena arena = arenaService.getOrThrow(court.getArenaId());
        assertOwnerOrAdmin(arena, requester);
        courtRepository.delete(court);
    }

    @Transactional(readOnly = true)
    public Court getOrThrow(UUID id) {
        return courtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quadra não encontrada"));
    }

    private void assertOwnerOrAdmin(Arena arena, User requester) {
        boolean isOwner = arena.getOwnerId().equals(requester.getId());
        boolean isAdmin = requester.getRole() == User.Role.SUPER_ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("Você não tem permissão sobre esta arena");
        }
    }
}
