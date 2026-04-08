package com.smartcommunity.platform.workorder;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkOrderAttachmentRepository extends JpaRepository<WorkOrderAttachment, Long> {

    List<WorkOrderAttachment> findByWorkOrderIdOrderByCreatedAtAsc(Long workOrderId);
}
