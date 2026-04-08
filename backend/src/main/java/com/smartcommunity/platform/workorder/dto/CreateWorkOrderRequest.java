package com.smartcommunity.platform.workorder.dto;

import com.smartcommunity.platform.workorder.WorkOrderPriority;
import com.smartcommunity.platform.workorder.WorkOrderType;
import java.util.List;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateWorkOrderRequest {

    @NotNull(message = "工单类型不能为空")
    private WorkOrderType type;

    @NotBlank(message = "工单标题不能为空")
    private String title;

    @NotBlank(message = "工单描述不能为空")
    private String description;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    @NotNull(message = "优先级不能为空")
    private WorkOrderPriority priority;

    private List<String> attachments;
}
