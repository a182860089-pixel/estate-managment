package com.smartcommunity.platform.workorder.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewWorkOrderRequest {

    @NotNull(message = "满意度评分不能为空")
    @Min(value = 1, message = "满意度评分最低为 1")
    @Max(value = 5, message = "满意度评分最高为 5")
    private Integer satisfactionScore;

    private String feedback;
}
