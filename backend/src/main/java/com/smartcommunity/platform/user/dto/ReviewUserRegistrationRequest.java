package com.smartcommunity.platform.user.dto;

import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewUserRegistrationRequest {

    @Size(max = 255, message = "审核备注长度不能超过255位")
    private String remark;
}
