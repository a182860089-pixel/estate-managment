package com.smartcommunity.platform.auth.dto;

import com.smartcommunity.platform.user.UserApprovalStatus;
import com.smartcommunity.platform.user.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegistrationResponse {

    private Long id;
    private String username;
    private String displayName;
    private UserRole role;
    private UserApprovalStatus approvalStatus;
}
