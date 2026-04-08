package com.smartcommunity.platform.workorder;

import com.smartcommunity.platform.common.api.ApiResponse;
import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.user.CommunityUser;
import com.smartcommunity.platform.user.CommunityUserRepository;
import com.smartcommunity.platform.workorder.dto.CreateWorkOrderRequest;
import com.smartcommunity.platform.workorder.dto.ReviewWorkOrderRequest;
import com.smartcommunity.platform.workorder.dto.UpdateWorkOrderStatusRequest;
import com.smartcommunity.platform.workorder.dto.WorkOrderDetailResponse;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;
    private final CommunityUserRepository communityUserRepository;

    @GetMapping("/api/admin/work-orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<WorkOrder>> adminWorkOrders() {
        return ApiResponse.success(workOrderService.listAll());
    }

    @GetMapping("/api/admin/work-orders/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<WorkOrderDetailResponse> adminWorkOrderDetail(@PathVariable Long id) {
        return ApiResponse.success(workOrderService.getDetailForAdminOrStaff(id));
    }

    @GetMapping("/api/staff/work-orders")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ApiResponse<List<WorkOrder>> staffWorkOrders() {
        return ApiResponse.success(workOrderService.listAll());
    }

    @GetMapping("/api/staff/work-orders/{id}")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ApiResponse<WorkOrderDetailResponse> staffWorkOrderDetail(@PathVariable Long id) {
        return ApiResponse.success(workOrderService.getDetailForAdminOrStaff(id));
    }

    @GetMapping("/api/owner/work-orders")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<List<WorkOrder>> ownerWorkOrders(Authentication authentication) {
        CommunityUser owner = currentUser(authentication);
        return ApiResponse.success(
            workOrderService.listByOwner(owner.getLinkedPropertyCode(), owner.getUsername(), owner.getDisplayName())
        );
    }

    @GetMapping("/api/owner/work-orders/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<WorkOrderDetailResponse> ownerWorkOrderDetail(
        Authentication authentication,
        @PathVariable Long id
    ) {
        CommunityUser owner = currentUser(authentication);
        return ApiResponse.success(
            workOrderService.getDetailForOwner(
                owner.getLinkedPropertyCode(),
                owner.getUsername(),
                owner.getDisplayName(),
                id
            )
        );
    }

    @PostMapping("/api/owner/work-orders")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<WorkOrder> createWorkOrder(
        Authentication authentication,
        @Valid @RequestBody CreateWorkOrderRequest request
    ) {
        CommunityUser owner = currentUser(authentication);
        return ApiResponse.success(
            "工单创建成功",
            workOrderService.create(
                owner.getLinkedPropertyCode(),
                owner.getUsername(),
                owner.getDisplayName(),
                request
            )
        );
    }

    @PatchMapping("/api/staff/work-orders/{id}/status")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ApiResponse<WorkOrder> updateStatus(
        Authentication authentication,
        @PathVariable Long id,
        @Valid @RequestBody UpdateWorkOrderStatusRequest request
    ) {
        CommunityUser operator = currentUser(authentication);
        return ApiResponse.success(
            "工单状态更新成功",
            workOrderService.updateStatus(id, request, operator.getDisplayName(), operator.getRole())
        );
    }

    @PostMapping("/api/owner/work-orders/{id}/review")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<WorkOrder> reviewWorkOrder(
        Authentication authentication,
        @PathVariable Long id,
        @Valid @RequestBody ReviewWorkOrderRequest request
    ) {
        CommunityUser owner = currentUser(authentication);
        return ApiResponse.success(
            "工单评价已提交",
            workOrderService.reviewByOwner(
                id,
                owner.getLinkedPropertyCode(),
                owner.getUsername(),
                owner.getDisplayName(),
                request
            )
        );
    }

    private CommunityUser currentUser(Authentication authentication) {
        return communityUserRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new BusinessException("当前用户不存在"));
    }
}
