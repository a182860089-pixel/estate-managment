package com.smartcommunity.platform.auth;

import com.smartcommunity.platform.auth.dto.CurrentUserResponse;
import com.smartcommunity.platform.auth.dto.LoginRequest;
import com.smartcommunity.platform.auth.dto.LoginResponse;
import com.smartcommunity.platform.auth.dto.RegisterRequest;
import com.smartcommunity.platform.auth.dto.RegistrationResponse;
import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.security.JwtTokenProvider;
import com.smartcommunity.platform.user.CommunityUser;
import com.smartcommunity.platform.user.CommunityUserRepository;
import com.smartcommunity.platform.user.UserApprovalStatus;
import com.smartcommunity.platform.user.UserRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final CommunityUserRepository communityUserRepository;
    private final UserRegistrationService userRegistrationService;

    public LoginResponse login(LoginRequest request) {
        CommunityUser user = communityUserRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new BusinessException("用户不存在"));

        UserApprovalStatus approvalStatus = userRegistrationService.resolveApprovalStatus(user);
        if (approvalStatus == UserApprovalStatus.PENDING) {
            throw new BusinessException("账号已提交注册申请，待管理员审核通过后才能登录");
        }
        if (approvalStatus == UserApprovalStatus.REJECTED) {
            throw new BusinessException("注册申请未通过审核，请联系管理员或重新提交申请");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException("账号已被停用，请联系管理员");
        }

        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtTokenProvider.generateToken((UserDetails) authentication.getPrincipal());
        return new LoginResponse(
            token,
            "Bearer",
            jwtTokenProvider.extractExpiration(token),
            toCurrentUser(user)
        );
    }

    public RegistrationResponse registerOwner(RegisterRequest request) {
        return userRegistrationService.registerOwner(request);
    }

    public RegistrationResponse registerStaff(RegisterRequest request) {
        return userRegistrationService.registerStaff(request);
    }

    public CurrentUserResponse currentUser(String username) {
        CommunityUser user = communityUserRepository.findByUsername(username)
            .orElseThrow(() -> new BusinessException("用户不存在"));
        return toCurrentUser(user);
    }

    private CurrentUserResponse toCurrentUser(CommunityUser user) {
        return new CurrentUserResponse(
            user.getId(),
            user.getUsername(),
            user.getDisplayName(),
            user.getPhone(),
            user.getRole(),
            user.getLinkedPropertyCode(),
            user.getDepartment()
        );
    }
}
