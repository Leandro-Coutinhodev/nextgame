package com.nextgame.app.dtos;

import com.nextgame.app.entities.Incident;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class IncidentDto {

    @Data
    public static class IncidentRequest {
        @NotNull(message = "Arena é obrigatória")
        private UUID arenaId;

        @NotBlank(message = "Título é obrigatório")
        private String title;

        private String description;

        @NotNull(message = "Severidade é obrigatória")
        private Incident.Severity severity;

        @NotNull(message = "Categoria é obrigatória")
        private Incident.Category category;

        private List<String> imagePaths;
    }

    @Data
    public static class ResolveRequest {
        private String resolutionNotes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IncidentResponse {
        private UUID id;
        private UUID arenaId;
        private UUID reporterId;
        private String reporterName;
        private String reporterRole;
        private String title;
        private String description;
        private Incident.Severity severity;
        private Incident.Category category;
        private List<String> imagePaths;
        private Incident.Status status;
        private String resolutionNotes;
        private Instant createdAt;
        private Instant resolvedAt;

        public static IncidentResponse from(Incident i) {
            return IncidentResponse.builder()
                    .id(i.getId())
                    .arenaId(i.getArenaId())
                    .reporterId(i.getReporterId())
                    .reporterName(i.getReporterName())
                    .reporterRole(i.getReporterRole())
                    .title(i.getTitle())
                    .description(i.getDescription())
                    .severity(i.getSeverity())
                    .category(i.getCategory())
                    .imagePaths(i.getImagePaths())
                    .status(i.getStatus())
                    .resolutionNotes(i.getResolutionNotes())
                    .createdAt(i.getCreatedAt())
                    .resolvedAt(i.getResolvedAt())
                    .build();
        }
    }
}
