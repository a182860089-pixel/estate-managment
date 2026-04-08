package com.smartcommunity.platform.billing;

import com.smartcommunity.platform.billing.dto.BillGenerationResponse;
import com.smartcommunity.platform.billing.dto.ChargeItemUpsertRequest;
import com.smartcommunity.platform.billing.dto.GenerateBillsRequest;
import com.smartcommunity.platform.billing.dto.PayBillRequest;
import com.smartcommunity.platform.billing.dto.PaymentOrderResponse;
import com.smartcommunity.platform.billing.dto.PaymentRecordResponse;
import com.smartcommunity.platform.billing.dto.StaffBillingInfoResponse;
import com.smartcommunity.platform.common.api.ApiResponse;
import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.user.CommunityUser;
import com.smartcommunity.platform.user.CommunityUserRepository;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;
    private final CommunityUserRepository communityUserRepository;

    @GetMapping("/api/admin/charge-items")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ChargeItem>> adminChargeItems() {
        return ApiResponse.success(billingService.listChargeItems());
    }

    @PostMapping("/api/admin/charge-items")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ChargeItem> createChargeItem(@Valid @RequestBody ChargeItemUpsertRequest request) {
        return ApiResponse.success("\u6536\u8d39\u9879\u76ee\u521b\u5efa\u6210\u529f", billingService.createChargeItem(request));
    }

    @PutMapping("/api/admin/charge-items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ChargeItem> updateChargeItem(
        @PathVariable Long id,
        @Valid @RequestBody ChargeItemUpsertRequest request
    ) {
        return ApiResponse.success("\u6536\u8d39\u9879\u76ee\u66f4\u65b0\u6210\u529f", billingService.updateChargeItem(id, request));
    }

    @DeleteMapping("/api/admin/charge-items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteChargeItem(@PathVariable Long id) {
        billingService.deleteChargeItem(id);
        return ApiResponse.success("\u6536\u8d39\u9879\u76ee\u5220\u9664\u6210\u529f", null);
    }

    @PostMapping("/api/admin/bills/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BillGenerationResponse> generateBills(@Valid @RequestBody GenerateBillsRequest request) {
        return ApiResponse.success("\u8d26\u5355\u751f\u6210\u5b8c\u6210", billingService.generateBills(request));
    }

    @GetMapping("/api/admin/bills")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<Bill>> adminBills() {
        return ApiResponse.success(billingService.listAllBills());
    }

    @GetMapping("/api/admin/payment-records")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<PaymentRecordResponse>> adminPaymentRecords() {
        return ApiResponse.success(billingService.listAllPaymentRecords());
    }

    @GetMapping("/api/staff/properties/{propertyCode}/billing-info")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ApiResponse<StaffBillingInfoResponse> staffBillingInfo(@PathVariable String propertyCode) {
        return ApiResponse.success(billingService.getStaffBillingInfo(propertyCode));
    }

    @GetMapping("/api/owner/bills")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<List<Bill>> ownerBills(Authentication authentication) {
        return ApiResponse.success(billingService.listOwnerBills(currentUser(authentication).getLinkedPropertyCode()));
    }

    @GetMapping("/api/owner/payment-records")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<List<PaymentRecordResponse>> ownerPaymentRecords(Authentication authentication) {
        CommunityUser owner = currentUser(authentication);
        return ApiResponse.success(billingService.listOwnerPaymentRecords(owner.getLinkedPropertyCode()));
    }

    @PostMapping("/api/owner/bills/{billId}/pay")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<PaymentOrderResponse> payBill(
        Authentication authentication,
        @PathVariable Long billId,
        @Valid @RequestBody PayBillRequest request
    ) {
        CommunityUser owner = currentUser(authentication);
        return ApiResponse.success(
            "\u6c99\u7bb1\u652f\u4ed8\u5355\u5df2\u521b\u5efa\uff0c\u8bf7\u5b8c\u6210\u6a21\u62df\u652f\u4ed8\u786e\u8ba4",
            billingService.payOwnerBill(owner.getLinkedPropertyCode(), billId, request)
        );
    }

    @PostMapping("/api/owner/payments/{paymentNo}/sandbox-confirm")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<PaymentRecordResponse> confirmSandboxPayment(
        Authentication authentication,
        @PathVariable String paymentNo
    ) {
        CommunityUser owner = currentUser(authentication);
        return ApiResponse.success(
            "\u6c99\u7bb1\u652f\u4ed8\u786e\u8ba4\u6210\u529f",
            billingService.confirmOwnerSandboxPayment(owner.getLinkedPropertyCode(), paymentNo)
        );
    }

    @PostMapping("/api/admin/bills/{billId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Bill> refundBill(@PathVariable Long billId) {
        return ApiResponse.success("\u9000\u6b3e\u5904\u7406\u5b8c\u6210", billingService.refundBill(billId));
    }

    private CommunityUser currentUser(Authentication authentication) {
        return communityUserRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new BusinessException("\u5f53\u524d\u7528\u6237\u4e0d\u5b58\u5728"));
    }
}
