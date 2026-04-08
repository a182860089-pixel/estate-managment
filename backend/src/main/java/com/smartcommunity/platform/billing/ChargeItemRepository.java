package com.smartcommunity.platform.billing;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargeItemRepository extends JpaRepository<ChargeItem, Long> {

    Optional<ChargeItem> findByItemCode(String itemCode);

    boolean existsByItemCode(String itemCode);

    List<ChargeItem> findAllByOrderByActiveDescCreatedAtDesc();
}
