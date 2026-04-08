package com.smartcommunity.platform.dashboard;

import com.smartcommunity.platform.common.api.ApiResponse;
import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.dashboard.dto.DashboardOverviewResponse;
import com.smartcommunity.platform.dashboard.dto.OwnerHomeResponse;
import com.smartcommunity.platform.user.CommunityUser;
import com.smartcommunity.platform.user.CommunityUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final CommunityUserRepository communityUserRepository;

    @GetMapping("/api/admin/dashboard/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DashboardOverviewResponse> overview() {
        return ApiResponse.success(dashboardService.overview());
    }

    @GetMapping("/api/owner/home")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<OwnerHomeResponse> ownerHome(Authentication authentication) {
        CommunityUser user = communityUserRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new BusinessException("当前用户不存在"));
        return ApiResponse.success(dashboardService.ownerHome(user.getLinkedPropertyCode()));
    }
}
