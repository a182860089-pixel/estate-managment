package com.smartcommunity.platform.dashboard;

import com.smartcommunity.platform.billing.Bill;
import com.smartcommunity.platform.billing.BillCategory;
import com.smartcommunity.platform.billing.BillRepository;
import com.smartcommunity.platform.billing.BillStatus;
import com.smartcommunity.platform.dashboard.dto.DashboardOverviewResponse;
import com.smartcommunity.platform.dashboard.dto.OwnerHomeResponse;
import com.smartcommunity.platform.notice.Notice;
import com.smartcommunity.platform.notice.NoticeService;
import com.smartcommunity.platform.property.PropertyService;
import com.smartcommunity.platform.property.PropertyUnit;
import com.smartcommunity.platform.property.ResidentProfile;
import com.smartcommunity.platform.user.UserRole;
import com.smartcommunity.platform.workorder.WorkOrder;
import com.smartcommunity.platform.workorder.WorkOrderRepository;
import com.smartcommunity.platform.workorder.WorkOrderStatus;
import com.smartcommunity.platform.workorder.WorkOrderType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final DateTimeFormatter TREND_FORMATTER = DateTimeFormatter.ofPattern("MM月");

    private final BillRepository billRepository;
    private final WorkOrderRepository workOrderRepository;
    private final NoticeService noticeService;
    private final PropertyService propertyService;

    public DashboardOverviewResponse overview() {
        List<Bill> bills = billRepository.findAll();
        List<WorkOrder> workOrders = workOrderRepository.findAll();
        List<Notice> notices = noticeService.listAll();

        BigDecimal totalAmount = bills.stream()
            .map(Bill::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paidAmount = bills.stream()
            .filter(bill -> bill.getStatus() == BillStatus.PAID)
            .map(Bill::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal overdueAmount = bills.stream()
            .filter(bill -> bill.getStatus() == BillStatus.OVERDUE || bill.getStatus() == BillStatus.UNPAID)
            .map(Bill::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal collectionRate = totalAmount.compareTo(BigDecimal.ZERO) == 0
            ? BigDecimal.ZERO
            : paidAmount.multiply(BigDecimal.valueOf(100)).divide(totalAmount, 2, RoundingMode.HALF_UP);

        long overdueBillCount = bills.stream()
            .filter(bill -> bill.getStatus() == BillStatus.OVERDUE || bill.getStatus() == BillStatus.UNPAID)
            .count();

        long pendingWorkOrderCount = workOrders.stream()
            .filter(workOrder -> workOrder.getStatus() != WorkOrderStatus.COMPLETED && workOrder.getStatus() != WorkOrderStatus.CLOSED)
            .count();
        long pendingAcceptanceWorkOrderCount = workOrders.stream()
            .filter(workOrder -> workOrder.getStatus() == WorkOrderStatus.CREATED)
            .count();

        double satisfactionScore = workOrders.stream()
            .map(WorkOrder::getSatisfactionScore)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .average()
            .orElse(0.0D);

        long completedWorkOrders = workOrders.stream()
            .filter(workOrder -> workOrder.getStatus() == WorkOrderStatus.COMPLETED || workOrder.getStatus() == WorkOrderStatus.CLOSED)
            .count();
        double workOrderCompletionRate = workOrders.isEmpty()
            ? 0.0D
            : roundDouble((completedWorkOrders * 100.0D) / workOrders.size());

        double averageHandleHours = roundDouble(workOrders.stream()
            .filter(workOrder -> workOrder.getAcceptedAt() != null && workOrder.getCompletedAt() != null)
            .mapToLong(workOrder -> Duration.between(workOrder.getAcceptedAt(), workOrder.getCompletedAt()).toHours())
            .average()
            .orElse(0.0D));

        List<DashboardOverviewResponse.ChartItem> billCategoryStats = Arrays.stream(BillCategory.values())
            .map(category -> new DashboardOverviewResponse.ChartItem(
                category.name(),
                bills.stream().filter(bill -> bill.getCategory() == category).count()
            ))
            .collect(Collectors.toList());

        List<DashboardOverviewResponse.ChartItem> workOrderTypeStats = Arrays.stream(WorkOrderType.values())
            .map(type -> new DashboardOverviewResponse.ChartItem(
                type.name(),
                workOrders.stream().filter(workOrder -> workOrder.getType() == type).count()
            ))
            .collect(Collectors.toList());

        List<DashboardOverviewResponse.ChartItem> noticeReadStats = Arrays.stream(UserRole.values())
            .map(role -> new DashboardOverviewResponse.ChartItem(
                role.name(),
                notices.stream()
                    .filter(notice -> notice.getTargetRole() == role)
                    .mapToLong(notice -> notice.getReadCount() == null ? 0L : notice.getReadCount())
                    .sum()
            ))
            .collect(Collectors.toList());

        List<DashboardOverviewResponse.StaffPerformanceItem> staffPerformance = workOrders.stream()
            .filter(workOrder -> workOrder.getAssigneeName() != null && !workOrder.getAssigneeName().isBlank())
            .collect(Collectors.groupingBy(WorkOrder::getAssigneeName))
            .entrySet()
            .stream()
            .map(entry -> new DashboardOverviewResponse.StaffPerformanceItem(
                entry.getKey(),
                entry.getValue().size(),
                entry.getValue().stream()
                    .filter(workOrder -> workOrder.getStatus() == WorkOrderStatus.COMPLETED || workOrder.getStatus() == WorkOrderStatus.CLOSED)
                    .count()
            ))
            .sorted(Comparator.comparing(DashboardOverviewResponse.StaffPerformanceItem::getCompletedOrders).reversed())
            .collect(Collectors.toList());

        return new DashboardOverviewResponse(
            collectionRate,
            paidAmount,
            overdueAmount,
            overdueBillCount,
            pendingWorkOrderCount,
            pendingAcceptanceWorkOrderCount,
            roundDouble(satisfactionScore),
            workOrderCompletionRate,
            averageHandleHours,
            billCategoryStats,
            workOrderTypeStats,
            noticeReadStats,
            staffPerformance,
            buildCollectionTrend(bills),
            buildSatisfactionTrend(workOrders)
        );
    }

    public OwnerHomeResponse ownerHome(String propertyCode) {
        PropertyUnit property = propertyService.getByCode(propertyCode);
        List<ResidentProfile> residents = propertyService.listResidentsByProperty(propertyCode);
        List<Bill> bills = billRepository.findByPropertyCodeOrderByDueDateDesc(propertyCode);
        List<Notice> latestNotices = noticeService.listForRole(UserRole.OWNER)
            .stream()
            .limit(5)
            .collect(Collectors.toList());
        List<WorkOrder> recentWorkOrders = workOrderRepository.findByPropertyCodeOrderByCreatedAtDesc(propertyCode)
            .stream()
            .limit(5)
            .collect(Collectors.toList());

        BigDecimal unpaidAmount = bills.stream()
            .filter(bill -> bill.getStatus() == BillStatus.UNPAID || bill.getStatus() == BillStatus.OVERDUE)
            .map(Bill::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        long unpaidBillCount = bills.stream()
            .filter(bill -> bill.getStatus() == BillStatus.UNPAID || bill.getStatus() == BillStatus.OVERDUE)
            .count();
        long pendingWorkOrderCount = recentWorkOrders.stream()
            .filter(workOrder -> workOrder.getStatus() != WorkOrderStatus.COMPLETED && workOrder.getStatus() != WorkOrderStatus.CLOSED)
            .count();

        return new OwnerHomeResponse(
            property,
            residents,
            unpaidBillCount,
            unpaidAmount,
            pendingWorkOrderCount,
            latestNotices,
            latestNotices,
            recentWorkOrders
        );
    }

    private List<DashboardOverviewResponse.TrendItem> buildCollectionTrend(List<Bill> bills) {
        Map<YearMonth, BigDecimal> grouped = initMonthlyAmountMap();
        for (Bill bill : bills) {
            if (bill.getStatus() != BillStatus.PAID || bill.getDueDate() == null) {
                continue;
            }
            YearMonth yearMonth = YearMonth.from(bill.getDueDate());
            if (grouped.containsKey(yearMonth)) {
                grouped.put(yearMonth, grouped.get(yearMonth).add(bill.getAmount()));
            }
        }
        return grouped.entrySet().stream()
            .map(entry -> new DashboardOverviewResponse.TrendItem(
                entry.getKey().atDay(1).format(TREND_FORMATTER),
                roundDouble(entry.getValue().doubleValue())
            ))
            .collect(Collectors.toList());
    }

    private List<DashboardOverviewResponse.TrendItem> buildSatisfactionTrend(List<WorkOrder> workOrders) {
        Map<YearMonth, List<Integer>> grouped = initMonthlyScoreMap();
        for (WorkOrder workOrder : workOrders) {
            if (workOrder.getCompletedAt() == null || workOrder.getSatisfactionScore() == null) {
                continue;
            }
            YearMonth yearMonth = YearMonth.from(workOrder.getCompletedAt());
            List<Integer> scores = grouped.get(yearMonth);
            if (scores != null) {
                scores.add(workOrder.getSatisfactionScore());
            }
        }

        List<DashboardOverviewResponse.TrendItem> trend = new ArrayList<DashboardOverviewResponse.TrendItem>();
        for (Map.Entry<YearMonth, List<Integer>> entry : grouped.entrySet()) {
            double value = entry.getValue().isEmpty()
                ? 0.0D
                : entry.getValue().stream().mapToInt(Integer::intValue).average().orElse(0.0D);
            trend.add(new DashboardOverviewResponse.TrendItem(
                entry.getKey().atDay(1).format(TREND_FORMATTER),
                roundDouble(value)
            ));
        }
        return trend;
    }

    private Map<YearMonth, BigDecimal> initMonthlyAmountMap() {
        Map<YearMonth, BigDecimal> grouped = new LinkedHashMap<YearMonth, BigDecimal>();
        YearMonth current = YearMonth.from(LocalDateTime.now());
        for (int index = 5; index >= 0; index--) {
            grouped.put(current.minusMonths(index), BigDecimal.ZERO);
        }
        return grouped;
    }

    private Map<YearMonth, List<Integer>> initMonthlyScoreMap() {
        Map<YearMonth, List<Integer>> grouped = new LinkedHashMap<YearMonth, List<Integer>>();
        YearMonth current = YearMonth.from(LocalDateTime.now());
        for (int index = 5; index >= 0; index--) {
            grouped.put(current.minusMonths(index), new ArrayList<Integer>());
        }
        return grouped;
    }

    private double roundDouble(double value) {
        return Math.round(value * 100.0D) / 100.0D;
    }
}
