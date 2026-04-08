package com.smartcommunity.platform.auth;

import com.smartcommunity.platform.auth.dto.CurrentUserResponse;
import com.smartcommunity.platform.auth.dto.LoginRequest;
import com.smartcommunity.platform.auth.dto.LoginResponse;
import com.smartcommunity.platform.auth.dto.RegisterRequest;
import com.smartcommunity.platform.auth.dto.RegistrationResponse;
import com.smartcommunity.platform.common.api.ApiResponse;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("登录成功", authService.login(request));
    }

    @PostMapping("/register/owner")
    public ApiResponse<RegistrationResponse> registerOwner(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success("业主注册申请已提交，待管理员审核", authService.registerOwner(request));
    }

    @PostMapping("/register/staff")
    public ApiResponse<RegistrationResponse> registerStaff(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success("员工注册申请已提交，待管理员审核", authService.registerStaff(request));
    }

    @GetMapping("/me")
    public ApiResponse<CurrentUserResponse> currentUser(Authentication authentication) {
        return ApiResponse.success(authService.currentUser(authentication.getName()));
    }
}
