package com.smartcommunity.platform.property;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResidentProfileRepository extends JpaRepository<ResidentProfile, Long> {

    long countByPropertyCode(String propertyCode);

    List<ResidentProfile> findByPropertyCode(String propertyCode);

    List<ResidentProfile> findByPropertyCodeOrderByCreatedAtDesc(String propertyCode);
}

