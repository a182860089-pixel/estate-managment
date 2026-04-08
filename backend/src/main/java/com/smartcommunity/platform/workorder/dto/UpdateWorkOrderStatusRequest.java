package com.smartcommunity.platform.workorder.dto;

import com.smartcommunity.platform.workorder.WorkOrderStatus;
import java.util.List;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateWorkOrderStatusRequest {

    @NotNull(message = "工单状态不能为空")
    private WorkOrderStatus status;

    private String assigneeName;
    private String feedback;
    private List<String> attachments;
}
