package com.smartcommunity.platform.billing.dto;

import com.smartcommunity.platform.billing.BillCategory;
import com.smartcommunity.platform.property.PropertyStatus;
import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChargeItemUpsertRequest {

    @NotBlank(message = "收费项目名称不能为空")
    private String itemName;

    @NotNull(message = "收费类型不能为空")
    private BillCategory category;

    @NotNull(message = "默认金额不能为空")
    @DecimalMin(value = "0.01", message = "默认金额必须大于 0")
    private BigDecimal defaultAmount;

    @NotNull(message = "启用状态不能为空")
    private Boolean active;

    private PropertyStatus targetPropertyStatus;
    private String description;
}
