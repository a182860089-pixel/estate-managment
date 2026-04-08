package com.smartcommunity.platform.security;

import com.smartcommunity.platform.user.CommunityUser;
import com.smartcommunity.platform.user.CommunityUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final CommunityUserRepository communityUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        CommunityUser user = communityUserRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));

        return User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .authorities(user.getRole().toAuthority())
            .disabled(!Boolean.TRUE.equals(user.getEnabled()))
            .build();
    }
}
