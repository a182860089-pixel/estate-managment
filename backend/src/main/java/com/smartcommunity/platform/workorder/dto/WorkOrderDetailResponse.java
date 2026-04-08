package com.smartcommunity.platform.workorder.dto;

import com.smartcommunity.platform.workorder.WorkOrder;
import com.smartcommunity.platform.workorder.WorkOrderAttachment;
import com.smartcommunity.platform.workorder.WorkOrderLog;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderDetailResponse {

    private WorkOrder workOrder;
    private List<WorkOrderAttachment> attachments;
    private List<WorkOrderLog> logs;
}
