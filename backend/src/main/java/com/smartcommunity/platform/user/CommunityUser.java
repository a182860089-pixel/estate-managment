package com.smartcommunity.platform.user;

import com.smartcommunity.platform.common.model.BaseEntity;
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
@Table(name = "community_user")
public class CommunityUser extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 64)
    private String displayName;

    @Column(length = 32)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserRole role;

    @Column(nullable = false)
    private Boolean enabled;

    @Column(length = 32)
    private String linkedPropertyCode;

    @Column(length = 64)
    private String department;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private UserApprovalStatus approvalStatus;

    @Column(length = 255)
    private String approvalRemark;

    @Column(length = 64)
    private String reviewedBy;

    private LocalDateTime reviewedAt;
}

