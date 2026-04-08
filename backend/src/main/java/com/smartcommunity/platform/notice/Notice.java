package com.smartcommunity.platform.notice;

import com.smartcommunity.platform.common.model.BaseEntity;
import com.smartcommunity.platform.user.UserRole;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import java.time.LocalDateTime;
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
@Table(name = "notice")
public class Notice extends BaseEntity {

    @Column(nullable = false, length = 128)
    private String title;

    @Column(nullable = false, length = 4000)
    private String content;

    @Column(nullable = false, length = 64)
    private String publisherName;

    private LocalDateTime publishAt;

    private LocalDateTime expireAt;

    @Column(nullable = false)
    private Boolean pinned;

    @Column(nullable = false)
    private Integer readCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserRole targetRole;

    @Column(length = 255)
    private String attachmentUrl;
}

