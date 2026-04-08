package com.smartcommunity.platform.workorder;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    boolean existsByOrderNo(String orderNo);

    long countByPropertyCode(String propertyCode);

    List<WorkOrder> findByPropertyCodeOrderByCreatedAtDesc(String propertyCode);
}

