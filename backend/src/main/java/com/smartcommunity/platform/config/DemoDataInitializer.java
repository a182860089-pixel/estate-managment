package com.smartcommunity.platform.config;

import com.smartcommunity.platform.billing.Bill;
import com.smartcommunity.platform.billing.BillCategory;
import com.smartcommunity.platform.billing.BillRepository;
import com.smartcommunity.platform.billing.BillStatus;
import com.smartcommunity.platform.billing.ChargeItem;
import com.smartcommunity.platform.billing.ChargeItemRepository;
import com.smartcommunity.platform.billing.PaymentChannel;
import com.smartcommunity.platform.billing.PaymentRecord;
import com.smartcommunity.platform.billing.PaymentRecordRepository;
import com.smartcommunity.platform.billing.PaymentStatus;
import com.smartcommunity.platform.inspection.InspectionStatus;
import com.smartcommunity.platform.inspection.InspectionTask;
import com.smartcommunity.platform.inspection.InspectionTaskRepository;
import com.smartcommunity.platform.notice.Notice;
import com.smartcommunity.platform.notice.NoticeReadRecord;
import com.smartcommunity.platform.notice.NoticeReadRecordRepository;
import com.smartcommunity.platform.notice.NoticeRepository;
import com.smartcommunity.platform.property.PropertyStatus;
import com.smartcommunity.platform.property.PropertyUnit;
import com.smartcommunity.platform.property.PropertyUnitRepository;
import com.smartcommunity.platform.property.ResidentProfile;
import com.smartcommunity.platform.property.ResidentProfileRepository;
import com.smartcommunity.platform.property.ResidentType;
import com.smartcommunity.platform.user.CommunityUser;
import com.smartcommunity.platform.user.CommunityUserRepository;
import com.smartcommunity.platform.user.UserApprovalStatus;
import com.smartcommunity.platform.user.UserRole;
import com.smartcommunity.platform.user.UserRegistrationService;
import com.smartcommunity.platform.workorder.WorkOrder;
import com.smartcommunity.platform.workorder.WorkOrderAttachment;
import com.smartcommunity.platform.workorder.WorkOrderAttachmentRepository;
import com.smartcommunity.platform.workorder.WorkOrderLog;
import com.smartcommunity.platform.workorder.WorkOrderLogRepository;
import com.smartcommunity.platform.workorder.WorkOrderPriority;
import com.smartcommunity.platform.workorder.WorkOrderRepository;
import com.smartcommunity.platform.workorder.WorkOrderStatus;
import com.smartcommunity.platform.workorder.WorkOrderType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DemoDataInitializer {

    private final PasswordEncoder passwordEncoder;
    private final UserRegistrationService userRegistrationService;

    @Bean
    public CommandLineRunner seedData(
        CommunityUserRepository userRepository,
        PropertyUnitRepository propertyUnitRepository,
        ResidentProfileRepository residentProfileRepository,
        BillRepository billRepository,
        PaymentRecordRepository paymentRecordRepository,
        ChargeItemRepository chargeItemRepository,
        WorkOrderRepository workOrderRepository,
        WorkOrderAttachmentRepository workOrderAttachmentRepository,
        WorkOrderLogRepository workOrderLogRepository,
        InspectionTaskRepository inspectionTaskRepository,
        NoticeRepository noticeRepository,
        NoticeReadRecordRepository noticeReadRecordRepository
    ) {
        return args -> {
            seedUsers(userRepository);
            userRegistrationService.backfillApprovalStatus();
            seedProperties(propertyUnitRepository);
            seedResidents(residentProfileRepository);
            seedChargeItems(chargeItemRepository);
            seedBills(billRepository);
            seedPaymentRecords(paymentRecordRepository);
            seedWorkOrders(workOrderRepository, workOrderAttachmentRepository, workOrderLogRepository);
            backfillWorkOrderReporterUsernames(userRepository, workOrderRepository);
            seedInspections(inspectionTaskRepository);
            seedNotices(noticeRepository, noticeReadRecordRepository);
        };
    }

    private void seedUsers(CommunityUserRepository userRepository) {
        if (userRepository.count() > 0) {
            return;
        }

        userRepository.save(CommunityUser.builder()
            .username("admin")
            .password(passwordEncoder.encode("admin123"))
            .displayName("平台管理员")
            .phone("13800000001")
            .role(UserRole.ADMIN)
            .enabled(true)
            .approvalStatus(UserApprovalStatus.APPROVED)
            .department("运营中心")
            .build());
        userRepository.save(CommunityUser.builder()
            .username("staff01")
            .password(passwordEncoder.encode("staff123"))
            .displayName("李管家")
            .phone("13800000002")
            .role(UserRole.STAFF)
            .enabled(true)
            .approvalStatus(UserApprovalStatus.APPROVED)
            .department("客户服务部")
            .build());
        userRepository.save(CommunityUser.builder()
            .username("owner01")
            .password(passwordEncoder.encode("owner123"))
            .displayName("王业主")
            .phone("13800000003")
            .role(UserRole.OWNER)
            .enabled(true)
            .approvalStatus(UserApprovalStatus.APPROVED)
            .linkedPropertyCode("A-1-101")
            .build());
    }

    private void seedProperties(PropertyUnitRepository propertyUnitRepository) {
        if (propertyUnitRepository.count() > 0) {
            return;
        }

        propertyUnitRepository.save(PropertyUnit.builder()
            .propertyCode("A-1-101")
            .buildingName("A栋")
            .unitNo("1单元")
            .roomNo("101")
            .area(new BigDecimal("128.50"))
            .ownerName("王业主")
            .ownerPhone("13800000003")
            .status(PropertyStatus.OCCUPIED)
            .build());
        propertyUnitRepository.save(PropertyUnit.builder()
            .propertyCode("A-1-102")
            .buildingName("A栋")
            .unitNo("1单元")
            .roomNo("102")
            .area(new BigDecimal("96.30"))
            .ownerName("李女士")
            .ownerPhone("13800000004")
            .status(PropertyStatus.RENTED)
            .build());
        propertyUnitRepository.save(PropertyUnit.builder()
            .propertyCode("B-2-201")
            .buildingName("B栋")
            .unitNo("2单元")
            .roomNo("201")
            .area(new BigDecimal("110.00"))
            .ownerName("张先生")
            .ownerPhone("13800000005")
            .status(PropertyStatus.VACANT)
            .build());
    }

    private void seedResidents(ResidentProfileRepository residentProfileRepository) {
        if (residentProfileRepository.count() > 0) {
            return;
        }

        residentProfileRepository.save(ResidentProfile.builder()
            .propertyCode("A-1-101")
            .residentName("王业主")
            .phone("13800000003")
            .residentType(ResidentType.OWNER)
            .moveInDate(LocalDate.of(2024, 6, 1))
            .emergencyContact("王太太")
            .emergencyPhone("13800000006")
            .build());
        residentProfileRepository.save(ResidentProfile.builder()
            .propertyCode("A-1-101")
            .residentName("王太太")
            .phone("13800000006")
            .residentType(ResidentType.FAMILY)
            .moveInDate(LocalDate.of(2024, 6, 1))
            .emergencyContact("王业主")
            .emergencyPhone("13800000003")
            .build());
        residentProfileRepository.save(ResidentProfile.builder()
            .propertyCode("A-1-102")
            .residentName("陈租客")
            .phone("13800000007")
            .residentType(ResidentType.TENANT)
            .moveInDate(LocalDate.of(2025, 1, 10))
            .emergencyContact("李女士")
            .emergencyPhone("13800000004")
            .build());
    }

    private void seedChargeItems(ChargeItemRepository chargeItemRepository) {
        if (chargeItemRepository.count() > 0) {
            return;
        }

        chargeItemRepository.save(ChargeItem.builder()
            .itemCode("CHARGEPROP")
            .itemName("物业费")
            .category(BillCategory.PROPERTY_FEE)
            .defaultAmount(new BigDecimal("480.00"))
            .active(true)
            .targetPropertyStatus(PropertyStatus.OCCUPIED)
            .description("按房屋物业服务周期收取")
            .build());
        chargeItemRepository.save(ChargeItem.builder()
            .itemCode("CHARGEPARK")
            .itemName("停车费")
            .category(BillCategory.PARKING_FEE)
            .defaultAmount(new BigDecimal("300.00"))
            .active(true)
            .targetPropertyStatus(PropertyStatus.OCCUPIED)
            .description("车位管理与月租费用")
            .build());
        chargeItemRepository.save(ChargeItem.builder()
            .itemCode("CHARGEWATER")
            .itemName("水费代缴")
            .category(BillCategory.WATER_FEE)
            .defaultAmount(new BigDecimal("86.00"))
            .active(true)
            .description("水费代缴账单")
            .build());
        chargeItemRepository.save(ChargeItem.builder()
            .itemCode("CHARGEELEC")
            .itemName("电费代缴")
            .category(BillCategory.ELECTRICITY_FEE)
            .defaultAmount(new BigDecimal("120.00"))
            .active(true)
            .description("电费代缴账单")
            .build());
    }

    private void seedBills(BillRepository billRepository) {
        if (billRepository.count() > 0) {
            return;
        }

        billRepository.save(Bill.builder()
            .billNo("BILL202603001")
            .propertyCode("A-1-101")
            .payerName("王业主")
            .category(BillCategory.PROPERTY_FEE)
            .amount(new BigDecimal("480.00"))
            .dueDate(LocalDate.now().plusDays(5))
            .status(BillStatus.UNPAID)
            .build());
        billRepository.save(Bill.builder()
            .billNo("BILL202603002")
            .propertyCode("A-1-101")
            .payerName("王业主")
            .category(BillCategory.PARKING_FEE)
            .amount(new BigDecimal("300.00"))
            .dueDate(LocalDate.now().minusDays(2))
            .status(BillStatus.OVERDUE)
            .build());
        billRepository.save(Bill.builder()
            .billNo("BILL202603003")
            .propertyCode("A-1-102")
            .payerName("李女士")
            .category(BillCategory.WATER_FEE)
            .amount(new BigDecimal("86.00"))
            .dueDate(LocalDate.now().minusDays(1))
            .status(BillStatus.PAID)
            .paymentChannel(PaymentChannel.WECHAT)
            .paidAt(LocalDateTime.now().minusDays(1))
            .build());
        billRepository.save(Bill.builder()
            .billNo("BILL202603004")
            .propertyCode("B-2-201")
            .payerName("张先生")
            .category(BillCategory.ELECTRICITY_FEE)
            .amount(new BigDecimal("120.00"))
            .dueDate(LocalDate.now().plusDays(8))
            .status(BillStatus.UNPAID)
            .build());
    }

    private void seedPaymentRecords(PaymentRecordRepository paymentRecordRepository) {
        if (paymentRecordRepository.count() > 0) {
            return;
        }

        paymentRecordRepository.save(PaymentRecord.builder()
            .paymentNo("PAY202603001")
            .billNo("BILL202603003")
            .amount(new BigDecimal("86.00"))
            .channel(PaymentChannel.WECHAT)
            .status(PaymentStatus.SUCCESS)
            .thirdTradeNo("SANDBOX-PAY202603001")
            .build());
    }

    private void seedWorkOrders(
        WorkOrderRepository workOrderRepository,
        WorkOrderAttachmentRepository workOrderAttachmentRepository,
        WorkOrderLogRepository workOrderLogRepository
    ) {
        if (workOrderRepository.count() == 0) {
            WorkOrder first = workOrderRepository.save(WorkOrder.builder()
                .orderNo("WO202603001")
                .propertyCode("A-1-101")
                .type(WorkOrderType.REPAIR)
                .title("厨房水管渗漏")
                .description("厨房水槽下方有轻微渗漏，希望尽快安排处理。")
                .reporterName("王业主")
                .reporterUsername("owner01")
                .assigneeName("李管家")
                .contactPhone("13800000003")
                .status(WorkOrderStatus.PROCESSING)
                .priority(WorkOrderPriority.HIGH)
                .acceptedAt(LocalDateTime.now().minusHours(5))
                .build());
            WorkOrder second = workOrderRepository.save(WorkOrder.builder()
                .orderNo("WO202603002")
                .propertyCode("A-1-102")
                .type(WorkOrderType.COMPLAINT)
                .title("地下车库照明不足")
                .description("B区地下车库拐角位置夜间照明偏暗，存在安全隐患。")
                .reporterName("陈租客")
                .assigneeName("李管家")
                .contactPhone("13800000007")
                .status(WorkOrderStatus.COMPLETED)
                .priority(WorkOrderPriority.MEDIUM)
                .acceptedAt(LocalDateTime.now().minusDays(2))
                .completedAt(LocalDateTime.now().minusDays(1))
                .satisfactionScore(5)
                .feedback("已更换照明灯带，并完成现场验收。")
                .build());
            WorkOrder third = workOrderRepository.save(WorkOrder.builder()
                .orderNo("WO202603003")
                .propertyCode("A-1-101")
                .type(WorkOrderType.SUGGESTION)
                .title("建议增加快递柜引导标识")
                .description("新住户较多，建议为快递柜区域增设更清晰的导向标识。")
                .reporterName("王业主")
                .reporterUsername("owner01")
                .contactPhone("13800000003")
                .status(WorkOrderStatus.CREATED)
                .priority(WorkOrderPriority.LOW)
                .build());

            workOrderAttachmentRepository.save(WorkOrderAttachment.builder()
                .workOrderId(first.getId())
                .fileName("kitchen-leak.jpg")
                .fileUrl("https://mock-storage.smart-community.local/work-orders/kitchen-leak.jpg")
                .uploaderName("王业主")
                .uploaderRole(UserRole.OWNER)
                .build());

            workOrderLogRepository.save(WorkOrderLog.builder()
                .workOrderId(first.getId())
                .action("CREATED")
                .operatorName("王业主")
                .operatorRole(UserRole.OWNER)
                .statusAfter(WorkOrderStatus.CREATED)
                .remark("业主提交工单")
                .build());
            workOrderLogRepository.save(WorkOrderLog.builder()
                .workOrderId(first.getId())
                .action("STATUS_UPDATED")
                .operatorName("李管家")
                .operatorRole(UserRole.STAFF)
                .statusBefore(WorkOrderStatus.CREATED)
                .statusAfter(WorkOrderStatus.PROCESSING)
                .remark("已上门排查，等待配件到位")
                .build());
            workOrderLogRepository.save(WorkOrderLog.builder()
                .workOrderId(second.getId())
                .action("CREATED")
                .operatorName("陈租客")
                .operatorRole(UserRole.OWNER)
                .statusAfter(WorkOrderStatus.CREATED)
                .remark("业主提交工单")
                .build());
            workOrderLogRepository.save(WorkOrderLog.builder()
                .workOrderId(second.getId())
                .action("REVIEWED")
                .operatorName("陈租客")
                .operatorRole(UserRole.OWNER)
                .statusBefore(WorkOrderStatus.COMPLETED)
                .statusAfter(WorkOrderStatus.CLOSED)
                .remark("业主评价：5 星；已更换照明灯带，并完成现场验收。")
                .build());
            workOrderLogRepository.save(WorkOrderLog.builder()
                .workOrderId(third.getId())
                .action("CREATED")
                .operatorName("王业主")
                .operatorRole(UserRole.OWNER)
                .statusAfter(WorkOrderStatus.CREATED)
                .remark("业主提交工单")
                .build());
        }

        ensureOwnerReviewDemo(workOrderRepository, workOrderAttachmentRepository, workOrderLogRepository);
    }

    private void ensureOwnerReviewDemo(
        WorkOrderRepository workOrderRepository,
        WorkOrderAttachmentRepository workOrderAttachmentRepository,
        WorkOrderLogRepository workOrderLogRepository
    ) {
        if (workOrderRepository.existsByOrderNo("WO202603004")) {
            return;
        }

        WorkOrder reviewDemo = workOrderRepository.save(WorkOrder.builder()
            .orderNo("WO202603004")
            .propertyCode("A-1-101")
            .type(WorkOrderType.COMPLAINT)
            .title("地下车库夜间照明偏暗")
            .description("3号楼地下车库拐角区域夜间照明不足，已完成灯具更换，等待业主确认服务体验。")
            .reporterName("王业主")
            .reporterUsername("owner01")
            .assigneeName("李管家")
            .contactPhone("13800000003")
            .status(WorkOrderStatus.COMPLETED)
            .priority(WorkOrderPriority.MEDIUM)
            .acceptedAt(LocalDateTime.now().minusDays(1).minusHours(3))
            .completedAt(LocalDateTime.now().minusHours(6))
            .feedback("已完成照明灯具更换，并补充张贴安全提示，请业主确认现场体验。")
            .attachments("https://mock-storage.smart-community.local/work-orders/garage-lighting-before.jpg")
            .build());

        workOrderAttachmentRepository.save(WorkOrderAttachment.builder()
            .workOrderId(reviewDemo.getId())
            .fileName("garage-lighting-before.jpg")
            .fileUrl("https://mock-storage.smart-community.local/work-orders/garage-lighting-before.jpg")
            .uploaderName("王业主")
            .uploaderRole(UserRole.OWNER)
            .build());
        workOrderAttachmentRepository.save(WorkOrderAttachment.builder()
            .workOrderId(reviewDemo.getId())
            .fileName("garage-lighting-after.jpg")
            .fileUrl("https://mock-storage.smart-community.local/work-orders/garage-lighting-after.jpg")
            .uploaderName("李管家")
            .uploaderRole(UserRole.STAFF)
            .build());

        workOrderLogRepository.save(WorkOrderLog.builder()
            .workOrderId(reviewDemo.getId())
            .action("CREATED")
            .operatorName("王业主")
            .operatorRole(UserRole.OWNER)
            .statusAfter(WorkOrderStatus.CREATED)
            .remark("业主提交投诉工单，并上传现场照片。")
            .build());
        workOrderLogRepository.save(WorkOrderLog.builder()
            .workOrderId(reviewDemo.getId())
            .action("STATUS_UPDATED")
            .operatorName("李管家")
            .operatorRole(UserRole.STAFF)
            .statusBefore(WorkOrderStatus.CREATED)
            .statusAfter(WorkOrderStatus.ASSIGNED)
            .remark("客服受理后已派单给夜班工程人员处理。")
            .build());
        workOrderLogRepository.save(WorkOrderLog.builder()
            .workOrderId(reviewDemo.getId())
            .action("STATUS_UPDATED")
            .operatorName("李管家")
            .operatorRole(UserRole.STAFF)
            .statusBefore(WorkOrderStatus.ASSIGNED)
            .statusAfter(WorkOrderStatus.PROCESSING)
            .remark("已完成现场勘查并安排更换照明灯具。")
            .build());
        workOrderLogRepository.save(WorkOrderLog.builder()
            .workOrderId(reviewDemo.getId())
            .action("STATUS_UPDATED")
            .operatorName("李管家")
            .operatorRole(UserRole.STAFF)
            .statusBefore(WorkOrderStatus.PROCESSING)
            .statusAfter(WorkOrderStatus.COMPLETED)
            .remark("已完成照明整改，等待业主评价后归档。")
            .build());
    }

    private void backfillWorkOrderReporterUsernames(
        CommunityUserRepository userRepository,
        WorkOrderRepository workOrderRepository
    ) {
        List<CommunityUser> users = userRepository.findAll();
        List<WorkOrder> workOrders = workOrderRepository.findAll();
        boolean changed = false;

        for (WorkOrder workOrder : workOrders) {
            if (workOrder.getReporterUsername() != null && !workOrder.getReporterUsername().isBlank()) {
                continue;
            }

            for (CommunityUser user : users) {
                if (user.getRole() != UserRole.OWNER) {
                    continue;
                }
                if (user.getLinkedPropertyCode() == null || !user.getLinkedPropertyCode().equals(workOrder.getPropertyCode())) {
                    continue;
                }
                if (user.getDisplayName() != null && user.getDisplayName().equals(workOrder.getReporterName())) {
                    workOrder.setReporterUsername(user.getUsername());
                    changed = true;
                    break;
                }
            }
        }

        if (changed) {
            workOrderRepository.saveAll(workOrders);
        }
    }

    private void seedInspections(InspectionTaskRepository inspectionTaskRepository) {
        if (inspectionTaskRepository.count() > 0) {
            return;
        }

        inspectionTaskRepository.save(InspectionTask.builder()
            .taskNo("INSP202603001")
            .taskName("消防泵房周巡检")
            .deviceName("消防泵组")
            .location("A栋负一层")
            .inspectorName("李管家")
            .status(InspectionStatus.COMPLETED)
            .scheduledAt(LocalDateTime.now().minusDays(1))
            .completedAt(LocalDateTime.now().minusDays(1).plusHours(2))
            .result("运行正常，压力值在标准范围内。")
            .build());
        inspectionTaskRepository.save(InspectionTask.builder()
            .taskNo("INSP202603002")
            .taskName("电梯机房日常巡检")
            .deviceName("2号电梯")
            .location("B栋顶层机房")
            .inspectorName("李管家")
            .status(InspectionStatus.PENDING)
            .scheduledAt(LocalDateTime.now().plusHours(4))
            .result("待执行")
            .build());
    }

    private void seedNotices(
        NoticeRepository noticeRepository,
        NoticeReadRecordRepository noticeReadRecordRepository
    ) {
        Notice ownerNotice = null;
        if (noticeRepository.count() == 0) {
            ownerNotice = noticeRepository.save(Notice.builder()
                .title("关于清明假期保洁安排的通知")
                .content("节日期间将增加公共区域保洁频次，请各位住户保持楼道畅通。")
                .publisherName("平台管理员")
                .publishAt(LocalDateTime.now().minusDays(1))
                .expireAt(LocalDateTime.now().plusDays(7))
                .pinned(true)
                .readCount(168)
                .targetRole(UserRole.OWNER)
                .build());
            noticeRepository.save(Notice.builder()
                .title("客服工单首响时效要求")
                .content("请客服人员在受理后 10 分钟内完成首次响应，紧急工单需电话回访。")
                .publisherName("平台管理员")
                .publishAt(LocalDateTime.now().minusHours(6))
                .expireAt(LocalDateTime.now().plusDays(30))
                .pinned(true)
                .readCount(23)
                .targetRole(UserRole.STAFF)
                .build());
            noticeRepository.save(Notice.builder()
                .title("2026年第一季度经营分析会安排")
                .content("请管理层于周五下午两点参加经营分析会，会议将汇报收费、工单与满意度数据。")
                .publisherName("平台管理员")
                .publishAt(LocalDateTime.now().minusHours(3))
                .expireAt(LocalDateTime.now().plusDays(15))
                .pinned(false)
                .readCount(8)
                .targetRole(UserRole.ADMIN)
                .build());
        } else {
            ownerNotice = noticeRepository.findAll().stream()
                .filter(notice -> notice.getTargetRole() == UserRole.OWNER)
                .findFirst()
                .orElse(null);
        }

        if (noticeReadRecordRepository.count() == 0 && ownerNotice != null) {
            noticeReadRecordRepository.save(NoticeReadRecord.builder()
                .noticeId(ownerNotice.getId())
                .username("owner01")
                .userRole(UserRole.OWNER)
                .readAt(LocalDateTime.now().minusHours(8))
                .build());
        }
    }
}
