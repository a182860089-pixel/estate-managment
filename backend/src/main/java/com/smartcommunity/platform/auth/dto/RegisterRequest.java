package com.smartcommunity.platform.auth.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(max = 64, message = "用户名长度不能超过64位")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度需为6到64位")
    private String password;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 64, message = "姓名长度不能超过64位")
    private String displayName;

    @NotBlank(message = "手机号不能为空")
    @Size(max = 32, message = "手机号长度不能超过32位")
    private String phone;

    @Size(max = 32, message = "房屋编码长度不能超过32位")
    private String linkedPropertyCode;

    @Size(max = 64, message = "部门长度不能超过64位")
    private String department;
}
