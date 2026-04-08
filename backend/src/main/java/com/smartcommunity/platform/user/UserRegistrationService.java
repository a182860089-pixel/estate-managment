package com.smartcommunity.platform.user;

import com.smartcommunity.platform.auth.dto.RegisterRequest;
import com.smartcommunity.platform.auth.dto.RegistrationResponse;
import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.property.PropertyUnitRepository;
import com.smartcommunity.platform.user.dto.UserRegistrationSummaryResponse;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserRegistrationService {

    private final CommunityUserRepository communityUserRepository;
    private final PropertyUnitRepository propertyUnitRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationResponse registerOwner(RegisterRequest request) {
        String propertyCode = normalize(request.getLinkedPropertyCode());
        if (propertyCode == null) {
            throw new BusinessException("业主注册必须填写房屋编码");
        }
        if (!propertyUnitRepository.findByPropertyCode(propertyCode).isPresent()) {
            throw new BusinessException("未找到对应房屋，请确认房屋编码后重试");
        }

        CommunityUser user = createPendingUser(request, UserRole.OWNER);
        user.setLinkedPropertyCode(propertyCode);
        user.setDepartment(null);
        return toRegistrationResponse(communityUserRepository.save(user));
    }

    public RegistrationResponse registerStaff(RegisterRequest request) {
        String department = normalize(request.getDepartment());
        if (department == null) {
            throw new BusinessException("员工注册必须填写所属部门");
        }

        CommunityUser user = createPendingUser(request, UserRole.STAFF);
        user.setDepartment(department);
        user.setLinkedPropertyCode(null);
        return toRegistrationResponse(communityUserRepository.save(user));
    }

    public List<UserRegistrationSummaryResponse> listRegistrations() {
        return communityUserRepository.findAll().stream()
            .filter(user -> user.getRole() != UserRole.ADMIN)
            .sorted(Comparator.comparing(CommunityUser::getCreatedAt).reversed())
            .map(this::toSummary)
            .collect(Collectors.toList());
    }

    public UserRegistrationSummaryResponse approveRegistration(Long id, String reviewer, String remark) {
        CommunityUser user = findReviewTarget(id);
        user.setApprovalStatus(UserApprovalStatus.APPROVED);
        user.setEnabled(true);
        user.setApprovalRemark(normalize(remark));
        user.setReviewedBy(reviewer);
        user.setReviewedAt(LocalDateTime.now());
        return toSummary(communityUserRepository.save(user));
    }

    public UserRegistrationSummaryResponse rejectRegistration(Long id, String reviewer, String remark) {
        CommunityUser user = findReviewTarget(id);
        user.setApprovalStatus(UserApprovalStatus.REJECTED);
        user.setEnabled(false);
        user.setApprovalRemark(normalize(remark));
        user.setReviewedBy(reviewer);
        user.setReviewedAt(LocalDateTime.now());
        return toSummary(communityUserRepository.save(user));
    }

    public void backfillApprovalStatus() {
        List<CommunityUser> users = communityUserRepository.findAll();
        boolean changed = false;

        for (CommunityUser user : users) {
            if (user.getApprovalStatus() != null) {
                continue;
            }
            user.setApprovalStatus(Boolean.TRUE.equals(user.getEnabled()) ? UserApprovalStatus.APPROVED : UserApprovalStatus.PENDING);
            changed = true;
        }

        if (changed) {
            communityUserRepository.saveAll(users);
        }
    }

    public UserApprovalStatus resolveApprovalStatus(CommunityUser user) {
        if (user.getApprovalStatus() != null) {
            return user.getApprovalStatus();
        }
        return Boolean.TRUE.equals(user.getEnabled()) ? UserApprovalStatus.APPROVED : UserApprovalStatus.PENDING;
    }

    private CommunityUser createPendingUser(RegisterRequest request, UserRole role) {
        String username = normalize(request.getUsername());
        if (username == null) {
            throw new BusinessException("用户名不能为空");
        }
        if (communityUserRepository.existsByUsername(username)) {
            throw new BusinessException("该用户名已存在，请更换后重试");
        }

        return CommunityUser.builder()
            .username(username)
            .password(passwordEncoder.encode(request.getPassword().trim()))
            .displayName(request.getDisplayName().trim())
            .phone(request.getPhone().trim())
            .role(role)
            .enabled(false)
            .approvalStatus(UserApprovalStatus.PENDING)
            .approvalRemark("待管理员审核")
            .build();
    }

    private CommunityUser findReviewTarget(Long id) {
        CommunityUser user = communityUserRepository.findById(id)
            .orElseThrow(() -> new BusinessException("未找到注册申请"));
        if (user.getRole() == UserRole.ADMIN) {
            throw new BusinessException("管理员账号不支持审核操作");
        }
        return user;
    }

    private RegistrationResponse toRegistrationResponse(CommunityUser user) {
        return new RegistrationResponse(
            user.getId(),
            user.getUsername(),
            user.getDisplayName(),
            user.getRole(),
            resolveApprovalStatus(user)
        );
    }

    private UserRegistrationSummaryResponse toSummary(CommunityUser user) {
        return new UserRegistrationSummaryResponse(
            user.getId(),
            user.getUsername(),
            user.getDisplayName(),
            user.getPhone(),
            user.getRole(),
            user.getEnabled(),
            user.getLinkedPropertyCode(),
            user.getDepartment(),
            resolveApprovalStatus(user),
            user.getApprovalRemark(),
            user.getReviewedBy(),
            user.getReviewedAt(),
            user.getCreatedAt()
        );
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
