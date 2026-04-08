package com.smartcommunity.platform.workorder;

import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.user.UserRole;
import com.smartcommunity.platform.workorder.dto.CreateWorkOrderRequest;
import com.smartcommunity.platform.workorder.dto.ReviewWorkOrderRequest;
import com.smartcommunity.platform.workorder.dto.UpdateWorkOrderStatusRequest;
import com.smartcommunity.platform.workorder.dto.WorkOrderDetailResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkOrderService {

    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final WorkOrderRepository workOrderRepository;
    private final WorkOrderAttachmentRepository workOrderAttachmentRepository;
    private final WorkOrderLogRepository workOrderLogRepository;

    public List<WorkOrder> listAll() {
        return workOrderRepository.findAll()
            .stream()
            .sorted(Comparator.comparing(WorkOrder::getCreatedAt).reversed())
            .collect(Collectors.toList());
    }

    public List<WorkOrder> listByOwner(String propertyCode, String reporterUsername, String reporterName) {
        return workOrderRepository.findByPropertyCodeOrderByCreatedAtDesc(propertyCode)
            .stream()
            .filter(workOrder -> canOwnerAccess(workOrder, reporterUsername, reporterName))
            .collect(Collectors.toList());
    }

    public WorkOrderDetailResponse getDetailForAdminOrStaff(Long id) {
        WorkOrder workOrder = getById(id);
        return buildDetail(workOrder);
    }

    public WorkOrderDetailResponse getDetailForOwner(
        String propertyCode,
        String reporterUsername,
        String reporterName,
        Long id
    ) {
        WorkOrder workOrder = getById(id);
        validateOwnerAccess(workOrder, propertyCode, reporterUsername, reporterName);
        return buildDetail(workOrder);
    }

    @Transactional
    public WorkOrder create(
        String propertyCode,
        String reporterUsername,
        String reporterName,
        CreateWorkOrderRequest request
    ) {
        String orderNo = "WO" + LocalDateTime.now().format(ORDER_NO_FORMATTER)
            + UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();

        WorkOrder workOrder = workOrderRepository.save(
            WorkOrder.builder()
                .orderNo(orderNo)
                .propertyCode(propertyCode)
                .type(request.getType())
                .title(request.getTitle())
                .description(request.getDescription())
                .reporterName(reporterName)
                .reporterUsername(reporterUsername)
                .contactPhone(request.getContactPhone())
                .priority(request.getPriority())
                .attachments(joinAttachments(request.getAttachments()))
                .status(WorkOrderStatus.CREATED)
                .build()
        );

        saveAttachments(workOrder.getId(), request.getAttachments(), reporterName, UserRole.OWNER);
        saveLog(workOrder.getId(), "CREATED", reporterName, UserRole.OWNER, null, WorkOrderStatus.CREATED, "业主提交工单");
        return workOrder;
    }

    @Transactional
    public WorkOrder updateStatus(
        Long id,
        UpdateWorkOrderStatusRequest request,
        String operatorName,
        UserRole operatorRole
    ) {
        WorkOrder workOrder = getById(id);
        WorkOrderStatus beforeStatus = workOrder.getStatus();

        workOrder.setStatus(request.getStatus());
        if (request.getAssigneeName() != null && !request.getAssigneeName().isBlank()) {
            workOrder.setAssigneeName(request.getAssigneeName().trim());
        }
        if (request.getFeedback() != null && !request.getFeedback().isBlank()) {
            workOrder.setFeedback(request.getFeedback().trim());
        }
        if (request.getStatus() == WorkOrderStatus.ACCEPTED || request.getStatus() == WorkOrderStatus.ASSIGNED) {
            if (workOrder.getAcceptedAt() == null) {
                workOrder.setAcceptedAt(LocalDateTime.now());
            }
        }
        if (request.getStatus() == WorkOrderStatus.PROCESSING && workOrder.getAcceptedAt() == null) {
            workOrder.setAcceptedAt(LocalDateTime.now());
        }
        if (request.getStatus() == WorkOrderStatus.COMPLETED || request.getStatus() == WorkOrderStatus.CLOSED) {
            workOrder.setCompletedAt(LocalDateTime.now());
        }
        workOrder.setAttachments(mergeAttachments(workOrder.getAttachments(), request.getAttachments()));
        WorkOrder saved = workOrderRepository.save(workOrder);

        saveAttachments(saved.getId(), request.getAttachments(), operatorName, operatorRole);
        saveLog(
            saved.getId(),
            "STATUS_UPDATED",
            operatorName,
            operatorRole,
            beforeStatus,
            saved.getStatus(),
            buildStatusRemark(request)
        );
        return saved;
    }

    @Transactional
    public WorkOrder reviewByOwner(
        Long id,
        String propertyCode,
        String reviewerUsername,
        String reviewerName,
        ReviewWorkOrderRequest request
    ) {
        WorkOrder workOrder = getById(id);
        validateOwnerAccess(workOrder, propertyCode, reviewerUsername, reviewerName);
        if (workOrder.getStatus() != WorkOrderStatus.COMPLETED && workOrder.getStatus() != WorkOrderStatus.CLOSED) {
            throw new BusinessException("仅已完成工单支持评价");
        }

        WorkOrderStatus beforeStatus = workOrder.getStatus();
        workOrder.setSatisfactionScore(request.getSatisfactionScore());
        if (request.getFeedback() != null && !request.getFeedback().isBlank()) {
            workOrder.setFeedback(request.getFeedback().trim());
        }
        workOrder.setStatus(WorkOrderStatus.CLOSED);
        if (workOrder.getCompletedAt() == null) {
            workOrder.setCompletedAt(LocalDateTime.now());
        }

        WorkOrder saved = workOrderRepository.save(workOrder);
        String remark = "业主评价：" + request.getSatisfactionScore() + " 星";
        if (request.getFeedback() != null && !request.getFeedback().isBlank()) {
            remark = remark + "；" + request.getFeedback().trim();
        }
        saveLog(saved.getId(), "REVIEWED", reviewerName, UserRole.OWNER, beforeStatus, saved.getStatus(), remark);
        return saved;
    }

    private WorkOrder getById(Long id) {
        return workOrderRepository.findById(id).orElseThrow(() -> new BusinessException("工单不存在"));
    }

    private void validateOwnerAccess(
        WorkOrder workOrder,
        String propertyCode,
        String reporterUsername,
        String reporterName
    ) {
        if (!propertyCode.equals(workOrder.getPropertyCode()) || !canOwnerAccess(workOrder, reporterUsername, reporterName)) {
            throw new BusinessException("只能查看或评价本人提交的工单");
        }
    }

    private boolean canOwnerAccess(WorkOrder workOrder, String reporterUsername, String reporterName) {
        if (reporterUsername != null && reporterUsername.equals(workOrder.getReporterUsername())) {
            return true;
        }

        return (workOrder.getReporterUsername() == null || workOrder.getReporterUsername().isBlank())
            && reporterName != null
            && reporterName.equals(workOrder.getReporterName());
    }

    private WorkOrderDetailResponse buildDetail(WorkOrder workOrder) {
        List<WorkOrderAttachment> attachments = workOrderAttachmentRepository.findByWorkOrderIdOrderByCreatedAtAsc(workOrder.getId());
        if (attachments.isEmpty() && workOrder.getAttachments() != null && !workOrder.getAttachments().isBlank()) {
            attachments = new ArrayList<WorkOrderAttachment>();
            String[] urls = workOrder.getAttachments().split(",");
            for (String url : urls) {
                if (url == null || url.isBlank()) {
                    continue;
                }
                attachments.add(
                    WorkOrderAttachment.builder()
                        .workOrderId(workOrder.getId())
                        .fileName(resolveFileName(url))
                        .fileUrl(url.trim())
                        .uploaderName(workOrder.getReporterName())
                        .uploaderRole(UserRole.OWNER)
                        .build()
                );
            }
        }

        List<WorkOrderLog> logs = workOrderLogRepository.findByWorkOrderIdOrderByCreatedAtAsc(workOrder.getId());
        return new WorkOrderDetailResponse(workOrder, attachments, logs);
    }

    private void saveAttachments(Long workOrderId, List<String> attachments, String uploaderName, UserRole uploaderRole) {
        if (attachments == null || attachments.isEmpty()) {
            return;
        }

        for (String fileUrl : attachments) {
            if (fileUrl == null || fileUrl.isBlank()) {
                continue;
            }
            workOrderAttachmentRepository.save(
                WorkOrderAttachment.builder()
                    .workOrderId(workOrderId)
                    .fileName(resolveFileName(fileUrl))
                    .fileUrl(fileUrl.trim())
                    .uploaderName(uploaderName)
                    .uploaderRole(uploaderRole)
                    .build()
            );
        }
    }

    private void saveLog(
        Long workOrderId,
        String action,
        String operatorName,
        UserRole operatorRole,
        WorkOrderStatus beforeStatus,
        WorkOrderStatus afterStatus,
        String remark
    ) {
        workOrderLogRepository.save(
            WorkOrderLog.builder()
                .workOrderId(workOrderId)
                .action(action)
                .operatorName(operatorName)
                .operatorRole(operatorRole)
                .statusBefore(beforeStatus)
                .statusAfter(afterStatus)
                .remark(remark)
                .build()
        );
    }

    private String buildStatusRemark(UpdateWorkOrderStatusRequest request) {
        List<String> parts = new ArrayList<String>();
        if (request.getAssigneeName() != null && !request.getAssigneeName().isBlank()) {
            parts.add("处理人：" + request.getAssigneeName().trim());
        }
        if (request.getFeedback() != null && !request.getFeedback().isBlank()) {
            parts.add(request.getFeedback().trim());
        }
        if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
            parts.add("上传附件 " + request.getAttachments().size() + " 项");
        }
        return String.join("；", parts);
    }

    private String joinAttachments(List<String> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return null;
        }
        return attachments.stream()
            .filter(item -> item != null && !item.isBlank())
            .map(String::trim)
            .collect(Collectors.joining(","));
    }

    private String mergeAttachments(String existing, List<String> attachments) {
        String appended = joinAttachments(attachments);
        if (existing == null || existing.isBlank()) {
            return appended;
        }
        if (appended == null || appended.isBlank()) {
            return existing;
        }
        return existing + "," + appended;
    }

    private String resolveFileName(String fileUrl) {
        String trimmed = fileUrl.trim();
        int lastSlash = trimmed.lastIndexOf('/');
        if (lastSlash >= 0 && lastSlash < trimmed.length() - 1) {
            return trimmed.substring(lastSlash + 1);
        }
        return trimmed;
    }
}
