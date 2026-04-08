package com.smartcommunity.platform.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GenerateBillsRequest {

    @NotNull(message = "收费项目不能为空")
    private Long chargeItemId;

    @NotNull(message = "应缴日期不能为空")
    private LocalDate dueDate;

    @DecimalMin(value = "0.01", message = "生成金额必须大于 0")
    private BigDecimal amount;

    private List<String> propertyCodes;
}
