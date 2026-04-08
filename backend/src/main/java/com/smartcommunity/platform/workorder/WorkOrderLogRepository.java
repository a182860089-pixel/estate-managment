package com.smartcommunity.platform.workorder;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkOrderLogRepository extends JpaRepository<WorkOrderLog, Long> {

    List<WorkOrderLog> findByWorkOrderIdOrderByCreatedAtAsc(Long workOrderId);
}
