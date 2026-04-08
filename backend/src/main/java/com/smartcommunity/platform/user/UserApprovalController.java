package com.smartcommunity.platform.user;

import com.smartcommunity.platform.common.api.ApiResponse;
import com.smartcommunity.platform.user.dto.ReviewUserRegistrationRequest;
import com.smartcommunity.platform.user.dto.UserRegistrationSummaryResponse;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserApprovalController {

    private final UserRegistrationService userRegistrationService;

    @GetMapping("/api/admin/user-registrations")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<UserRegistrationSummaryResponse>> listRegistrations() {
        return ApiResponse.success(userRegistrationService.listRegistrations());
    }

    @PostMapping("/api/admin/user-registrations/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserRegistrationSummaryResponse> approveRegistration(
        @PathVariable Long id,
        @Valid @RequestBody ReviewUserRegistrationRequest request,
        Authentication authentication
    ) {
        return ApiResponse.success(
            "注册申请已审核通过",
            userRegistrationService.approveRegistration(id, authentication.getName(), request.getRemark())
        );
    }

    @PostMapping("/api/admin/user-registrations/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserRegistrationSummaryResponse> rejectRegistration(
        @PathVariable Long id,
        @Valid @RequestBody ReviewUserRegistrationRequest request,
        Authentication authentication
    ) {
        return ApiResponse.success(
            "注册申请已驳回",
            userRegistrationService.rejectRegistration(id, authentication.getName(), request.getRemark())
        );
    }
}
