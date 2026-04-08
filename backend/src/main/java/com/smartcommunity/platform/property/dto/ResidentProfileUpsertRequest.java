package com.smartcommunity.platform.property.dto;

import com.smartcommunity.platform.property.ResidentType;
import java.time.LocalDate;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResidentProfileUpsertRequest {

    @NotBlank(message = "关联房屋不能为空")
    private String propertyCode;

    @NotBlank(message = "住户姓名不能为空")
    private String residentName;

    private String phone;

    @NotNull(message = "住户类型不能为空")
    private ResidentType residentType;

    private LocalDate moveInDate;
    private LocalDate moveOutDate;
    private String emergencyContact;
    private String emergencyPhone;
}
