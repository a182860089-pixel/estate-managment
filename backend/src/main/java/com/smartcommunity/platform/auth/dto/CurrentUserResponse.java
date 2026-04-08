package com.smartcommunity.platform.auth.dto;

import com.smartcommunity.platform.user.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserResponse {

    private Long id;
    private String username;
    private String displayName;
    private String phone;
    private UserRole role;
    private String linkedPropertyCode;
    private String department;
}
