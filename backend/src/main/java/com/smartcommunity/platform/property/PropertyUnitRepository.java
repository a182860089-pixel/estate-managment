package com.smartcommunity.platform.property;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyUnitRepository extends JpaRepository<PropertyUnit, Long> {

    boolean existsByPropertyCode(String propertyCode);

    boolean existsByPropertyCodeAndIdNot(String propertyCode, Long id);

    Optional<PropertyUnit> findByPropertyCode(String propertyCode);

    List<PropertyUnit> findByPropertyCodeIn(List<String> propertyCodes);
}

