package com.smartcommunity.platform.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommunityUserRepository extends JpaRepository<CommunityUser, Long> {

    Optional<CommunityUser> findByUsername(String username);

    boolean existsByUsername(String username);
}

