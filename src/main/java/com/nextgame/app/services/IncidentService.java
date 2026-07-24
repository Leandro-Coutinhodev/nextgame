package com.nextgame.app.services;

import com.nextgame.app.dtos.IncidentDto.*;
import com.nextgame.app.entities.Incident;
import com.nextgame.app.entities.User;
import com.nextgame.app.exceptions.ForbiddenException;
import com.nextgame.app.exceptions.ResourceNotFoundException;
import com.nextgame.app.repositories.ArenaRepository;
import com.nextgame.app.repositories.IncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final ArenaRepository arenaRepository;

    @Transactional
    public IncidentResponse create(IncidentRequest req, User reporter) {
        Incident incident = Incident.builder()
                .arenaId(req.getArenaId())
                .reporterId(reporter.getId())
                .reporterName(reporter.getName())
                .reporterRole(reporter.getRole().name().toLowerCase())
                .title(req.getTitle())
                .description(req.getDescription())
                .severity(req.getSeverity())
                .category(req.getCategory())
                .imagePaths(req.getImagePaths())
                .status(Incident.Status.OPEN)
                .build();

        return IncidentResponse.from(incidentRepository.save(incident));
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> findByArena(UUID arenaId) {
        return incidentRepository.findByArenaIdOrderByCreatedAtDesc(arenaId).stream()
                .map(IncidentResponse::from)
                .collect(Collectors.toList());
    }

    /** Caixa de entrada do dono: todos os incidentes de todas as suas arenas. */
    @Transactional(readOnly = true)
    public List<IncidentResponse> findOwnerInbox(UUID ownerId) {
        List<UUID> arenaIds = arenaRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(a -> a.getId())
                .collect(Collectors.toList());
        if (arenaIds.isEmpty()) return List.of();
        return incidentRepository.findByArenaIds(arenaIds).stream()
                .map(IncidentResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public IncidentResponse resolve(UUID id, String resolutionNotes, User requester) {
        Incident incident = getOrThrow(id);
        assertCanManage(incident, requester);

        incident.setStatus(Incident.Status.RESOLVED);
        incident.setResolutionNotes(resolutionNotes);
        incident.setResolvedAt(Instant.now());
        return IncidentResponse.from(incidentRepository.save(incident));
    }

    @Transactional
    public void delete(UUID id, User requester) {
        Incident incident = getOrThrow(id);
        assertCanManage(incident, requester);
        incidentRepository.delete(incident);
    }

    @Transactional(readOnly = true)
    public Incident getOrThrow(UUID id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incidente não encontrado"));
    }

    private void assertCanManage(Incident incident, User requester) {
        if (requester.getRole() == User.Role.SUPER_ADMIN) return;

        boolean isReporter = incident.getReporterId().equals(requester.getId());
        boolean isArenaOwner = requester.getRole() == User.Role.ARENA_OWNER &&
                arenaRepository.findById(incident.getArenaId())
                        .map(a -> a.getOwnerId().equals(requester.getId()))
                        .orElse(false);

        if (!isReporter && !isArenaOwner) {
            throw new ForbiddenException("Você não tem permissão sobre este incidente");
        }
    }
}
