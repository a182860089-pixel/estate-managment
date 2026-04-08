package com.smartcommunity.platform.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverviewResponse {

    private BigDecimal collectionRate;
    private BigDecimal paidAmount;
    private BigDecimal overdueAmount;
    private long overdueBillCount;
    private long pendingWorkOrderCount;
    private long pendingAcceptanceWorkOrderCount;
    private double satisfactionScore;
    private double workOrderCompletionRate;
    private double averageHandleHours;
    private List<ChartItem> billCategoryStats;
    private List<ChartItem> workOrderTypeStats;
    private List<ChartItem> noticeReadStats;
    private List<StaffPerformanceItem> staffPerformance;
    private List<TrendItem> collectionTrend;
    private List<TrendItem> satisfactionTrend;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartItem {
        private String label;
        private long value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StaffPerformanceItem {
        private String assigneeName;
        private long totalOrders;
        private long completedOrders;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendItem {
        private String label;
        private double value;
    }
}
