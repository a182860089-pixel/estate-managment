package com.smartcommunity.platform.notice;

import com.smartcommunity.platform.user.UserRole;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    List<Notice> findByTargetRoleInAndExpireAtAfter(List<UserRole> roles, LocalDateTime expireAt);

    List<Notice> findByTargetRoleAndExpireAtAfter(UserRole role, LocalDateTime expireAt);
}

