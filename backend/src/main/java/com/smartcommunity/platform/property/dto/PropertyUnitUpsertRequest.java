package com.smartcommunity.platform.property.dto;

import com.smartcommunity.platform.property.PropertyStatus;
import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PropertyUnitUpsertRequest {

    @NotBlank(message = "房屋编码不能为空")
    private String propertyCode;

    @NotBlank(message = "楼栋不能为空")
    private String buildingName;

    @NotBlank(message = "单元不能为空")
    private String unitNo;

    @NotBlank(message = "房号不能为空")
    private String roomNo;

    @NotNull(message = "建筑面积不能为空")
    @DecimalMin(value = "0.01", message = "建筑面积必须大于 0")
    private BigDecimal area;

    @NotBlank(message = "业主姓名不能为空")
    private String ownerName;

    private String ownerPhone;

    @NotNull(message = "房屋状态不能为空")
    private PropertyStatus status;
}
