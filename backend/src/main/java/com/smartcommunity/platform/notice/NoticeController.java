package com.smartcommunity.platform.notice;

import com.smartcommunity.platform.common.api.ApiResponse;
import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.notice.dto.CreateNoticeRequest;
import com.smartcommunity.platform.user.CommunityUser;
import com.smartcommunity.platform.user.CommunityUserRepository;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;
    private final CommunityUserRepository communityUserRepository;

    @GetMapping("/api/common/notices")
    public ApiResponse<List<Notice>> commonNotices(Authentication authentication) {
        return ApiResponse.success(noticeService.listForRole(currentUser(authentication).getRole()));
    }

    @GetMapping("/api/common/notices/{id}")
    public ApiResponse<Notice> commonNoticeDetail(Authentication authentication, @PathVariable Long id) {
        CommunityUser user = currentUser(authentication);
        return ApiResponse.success(noticeService.getForRole(id, user.getRole()));
    }

    @PostMapping("/api/common/notices/{id}/read")
    public ApiResponse<Notice> readNotice(Authentication authentication, @PathVariable Long id) {
        CommunityUser user = currentUser(authentication);
        return ApiResponse.success("公告已标记为已读", noticeService.markRead(id, user));
    }

    @GetMapping("/api/admin/notices")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<Notice>> adminNotices() {
        return ApiResponse.success(noticeService.listAll());
    }

    @GetMapping("/api/admin/notices/{id}/read-records")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<NoticeReadRecord>> adminNoticeReadRecords(@PathVariable Long id) {
        return ApiResponse.success(noticeService.listReadRecords(id));
    }

    @PostMapping("/api/admin/notices")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Notice> createNotice(
        Authentication authentication,
        @Valid @RequestBody CreateNoticeRequest request
    ) {
        return ApiResponse.success(
            "公告发布成功",
            noticeService.create(currentUser(authentication).getDisplayName(), request)
        );
    }

    private CommunityUser currentUser(Authentication authentication) {
        return communityUserRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new BusinessException("当前用户不存在"));
    }
}
