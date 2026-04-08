package com.smartcommunity.platform.notice;

import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.notice.dto.CreateNoticeRequest;
import com.smartcommunity.platform.user.CommunityUser;
import com.smartcommunity.platform.user.UserRole;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final NoticeReadRecordRepository noticeReadRecordRepository;

    public List<Notice> listForRole(UserRole role) {
        return noticeRepository.findByTargetRoleInAndExpireAtAfter(List.of(role), LocalDateTime.now())
            .stream()
            .sorted(
                Comparator.comparing(Notice::getPinned).reversed()
                    .thenComparing(Notice::getPublishAt, Comparator.reverseOrder())
            )
            .collect(Collectors.toList());
    }

    public List<Notice> listAll() {
        return noticeRepository.findAll()
            .stream()
            .sorted(
                Comparator.comparing(Notice::getPinned).reversed()
                    .thenComparing(Notice::getPublishAt, Comparator.reverseOrder())
            )
            .collect(Collectors.toList());
    }

    public Notice getForRole(Long id, UserRole role) {
        Notice notice = noticeRepository.findById(id).orElseThrow(() -> new BusinessException("公告不存在"));
        if (role != UserRole.ADMIN) {
            if (notice.getTargetRole() != role || notice.getExpireAt() == null || notice.getExpireAt().isBefore(LocalDateTime.now())) {
                throw new BusinessException("公告不存在或已失效");
            }
        }
        return notice;
    }

    public List<NoticeReadRecord> listReadRecords(Long noticeId) {
        return noticeReadRecordRepository.findByNoticeIdOrderByReadAtDesc(noticeId);
    }

    @Transactional
    public Notice create(String publisherName, CreateNoticeRequest request) {
        return noticeRepository.save(
            Notice.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .publisherName(publisherName)
                .publishAt(LocalDateTime.now())
                .expireAt(request.getExpireAt())
                .pinned(Boolean.TRUE.equals(request.getPinned()))
                .readCount(0)
                .targetRole(request.getTargetRole())
                .attachmentUrl(request.getAttachmentUrl())
                .build()
        );
    }

    @Transactional
    public Notice markRead(Long id, CommunityUser user) {
        Notice notice = getForRole(id, user.getRole());
        boolean alreadyRead = noticeReadRecordRepository.existsByNoticeIdAndUsername(id, user.getUsername());
        if (!alreadyRead) {
            noticeReadRecordRepository.save(
                NoticeReadRecord.builder()
                    .noticeId(id)
                    .username(user.getUsername())
                    .userRole(user.getRole())
                    .readAt(LocalDateTime.now())
                    .build()
            );
            notice.setReadCount((notice.getReadCount() == null ? 0 : notice.getReadCount()) + 1);
            notice = noticeRepository.save(notice);
        }
        return notice;
    }
}
