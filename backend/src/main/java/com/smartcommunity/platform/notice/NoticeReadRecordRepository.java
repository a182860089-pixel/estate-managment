package com.smartcommunity.platform.notice;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeReadRecordRepository extends JpaRepository<NoticeReadRecord, Long> {

    boolean existsByNoticeIdAndUsername(Long noticeId, String username);

    long countByNoticeId(Long noticeId);

    List<NoticeReadRecord> findByUsernameOrderByReadAtDesc(String username);

    List<NoticeReadRecord> findByNoticeIdOrderByReadAtDesc(Long noticeId);
}
