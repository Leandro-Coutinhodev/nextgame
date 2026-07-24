package com.nextgame.app.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OwnerSummary {
        private BigDecimal totalRevenue;
        private long totalBookings;
        private long confirmedBookings;
        private long cancelledBookings;
        private double occupancyRate;      // %
        private List<DailyRevenuePoint> revenueByDay;
        private List<SportRevenuePoint> revenueBySport;
        private List<CourtUsagePoint> courtUsage;
        private List<HeatmapPoint> heatmap;
        private long openIncidents;
        private long pendingArenas;
    }

    @Data @Builder public static class DailyRevenuePoint {
        private String date;
        private BigDecimal revenue;
        private long bookings;
    }

    @Data @Builder public static class SportRevenuePoint {
        private String sport;
        private BigDecimal revenue;
        private long bookings;
    }

    @Data @Builder public static class CourtUsagePoint {
        private String courtName;
        private long bookings;
        private double occupancyRate;
    }

    @Data @Builder public static class HeatmapPoint {
        private int weekday;    // 0 = segunda
        private String hour;    // "09:00"
        private long count;
    }

    @Data @Builder public static class AdminStats {
        private long totalUsers;
        private long totalArenas;
        private long approvedArenas;
        private long pendingArenas;
        private long totalBookings;
        private Map<String, Long> usersByRole;
    }
}
