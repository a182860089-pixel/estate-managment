package com.smartcommunity.platform.user.dto;

import com.smartcommunity.platform.user.UserApprovalStatus;
import com.smartcommunity.platform.user.UserRole;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserRegistrationSummaryResponse {

    private Long id;
    private String username;
    private String displayName;
    private String phone;
    private UserRole role;
    private Boolean enabled;
    private String linkedPropertyCode;
    private String department;
    private UserApprovalStatus approvalStatus;
    private String approvalRemark;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
}
