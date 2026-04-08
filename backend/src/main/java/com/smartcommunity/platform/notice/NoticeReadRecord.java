package com.smartcommunity.platform.notice;

import com.smartcommunity.platform.common.model.BaseEntity;
import com.smartcommunity.platform.user.UserRole;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notice_read_record")
public class NoticeReadRecord extends BaseEntity {

    @Column(nullable = false)
    private Long noticeId;

    @Column(nullable = false, length = 64)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserRole userRole;

    @Column(nullable = false)
    private LocalDateTime readAt;
}
