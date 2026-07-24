package com.nextgame.app.services;

import com.nextgame.app.dtos.DashboardDto.*;
import com.nextgame.app.entities.Arena;
import com.nextgame.app.entities.Booking;
import com.nextgame.app.entities.Court;
import com.nextgame.app.repositories.ArenaRepository;
import com.nextgame.app.repositories.BookingRepository;
import com.nextgame.app.repositories.CourtRepository;
import com.nextgame.app.repositories.IncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ArenaRepository arenaRepository;
    private final CourtRepository courtRepository;
    private final BookingRepository bookingRepository;
    private final IncidentRepository incidentRepository;

    @Transactional(readOnly = true)
    public OwnerSummary ownerSummary(UUID ownerId, int days) {
        List<Arena> arenas = arenaRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
        List<UUID> arenaIds = arenas.stream().map(Arena::getId).collect(Collectors.toList());

        if (arenaIds.isEmpty()) {
            return OwnerSummary.builder()
                    .totalRevenue(BigDecimal.ZERO).totalBookings(0).confirmedBookings(0)
                    .cancelledBookings(0).occupancyRate(0)
                    .revenueByDay(List.of()).revenueBySport(List.of())
                    .courtUsage(List.of()).heatmap(List.of())
                    .openIncidents(0).pendingArenas(0)
                    .build();
        }

        LocalDate since = LocalDate.now().minusDays(days);
        List<Booking> bookings = bookingRepository.findByArenaIdsSince(arenaIds, since);
        List<Court> courts = arenaIds.stream()
                .flatMap(id -> courtRepository.findByArenaIdOrderByName(id).stream())
                .collect(Collectors.toList());
        Map<UUID, Court> courtById = courts.stream().collect(Collectors.toMap(Court::getId, c -> c));

        BigDecimal totalRevenue = bookings.stream()
                .filter(b -> b.getPaymentStatus() == Booking.PaymentStatus.PAID)
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long confirmed = bookings.stream()
                .filter(b -> b.getStatus() == Booking.Status.CONFIRMED || b.getStatus() == Booking.Status.PAID
                        || b.getStatus() == Booking.Status.COMPLETED)
                .count();
        long cancelled = bookings.stream().filter(b -> b.getStatus() == Booking.Status.CANCELLED).count();

        double occupancy = bookings.isEmpty() ? 0
                : (100.0 * confirmed / bookings.size());

        // Receita por dia
        Map<LocalDate, List<Booking>> byDay = bookings.stream()
                .collect(Collectors.groupingBy(Booking::getDate));
        List<DailyRevenuePoint> revenueByDay = byDay.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> DailyRevenuePoint.builder()
                        .date(e.getKey().toString())
                        .revenue(sumPaid(e.getValue()))
                        .bookings(e.getValue().size())
                        .build())
                .collect(Collectors.toList());

        // Receita por esporte
        Map<String, List<Booking>> bySport = bookings.stream()
                .filter(b -> courtById.containsKey(b.getCourtId()))
                .collect(Collectors.groupingBy(b -> courtById.get(b.getCourtId()).getSportType().name()));
        List<SportRevenuePoint> revenueBySport = bySport.entrySet().stream()
                .map(e -> SportRevenuePoint.builder()
                        .sport(e.getKey())
                        .revenue(sumPaid(e.getValue()))
                        .bookings(e.getValue().size())
                        .build())
                .sorted(Comparator.comparing(SportRevenuePoint::getRevenue).reversed())
                .collect(Collectors.toList());

        // Utilização por quadra
        Map<UUID, List<Booking>> byCourt = bookings.stream().collect(Collectors.groupingBy(Booking::getCourtId));
        List<CourtUsagePoint> courtUsage = byCourt.entrySet().stream()
                .filter(e -> courtById.containsKey(e.getKey()))
                .map(e -> {
                    long total = e.getValue().size();
                    double rate = bookings.isEmpty() ? 0 : (100.0 * total / bookings.size());
                    return CourtUsagePoint.builder()
                            .courtName(courtById.get(e.getKey()).getName())
                            .bookings(total)
                            .occupancyRate(rate)
                            .build();
                })
                .sorted(Comparator.comparingLong(CourtUsagePoint::getBookings).reversed())
                .collect(Collectors.toList());

        // Heatmap dia da semana x hora
        Map<String, Long> heatmapCounts = new LinkedHashMap<>();
        for (Booking b : bookings) {
            int weekday = b.getDate().getDayOfWeek().getValue() - 1; // 0 = segunda
            String key = weekday + "_" + b.getStartTime().toString();
            heatmapCounts.merge(key, 1L, Long::sum);
        }
        List<HeatmapPoint> heatmap = heatmapCounts.entrySet().stream()
                .map(e -> {
                    String[] parts = e.getKey().split("_");
                    return HeatmapPoint.builder()
                            .weekday(Integer.parseInt(parts[0]))
                            .hour(parts[1])
                            .count(e.getValue())
                            .build();
                })
                .collect(Collectors.toList());

        long openIncidents = arenaIds.stream()
                .mapToLong(id -> incidentRepository.countByArenaIdAndStatus(id, com.nextgame.app.entities.Incident.Status.OPEN))
                .sum();
        long pendingArenas = arenas.stream().filter(a -> a.getStatus() == Arena.Status.PENDING).count();

        return OwnerSummary.builder()
                .totalRevenue(totalRevenue)
                .totalBookings(bookings.size())
                .confirmedBookings(confirmed)
                .cancelledBookings(cancelled)
                .occupancyRate(occupancy)
                .revenueByDay(revenueByDay)
                .revenueBySport(revenueBySport)
                .courtUsage(courtUsage)
                .heatmap(heatmap)
                .openIncidents(openIncidents)
                .pendingArenas(pendingArenas)
                .build();
    }

    private BigDecimal sumPaid(List<Booking> bookings) {
        return bookings.stream()
                .filter(b -> b.getPaymentStatus() == Booking.PaymentStatus.PAID)
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
