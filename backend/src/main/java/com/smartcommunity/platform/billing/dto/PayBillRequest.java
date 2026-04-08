package com.smartcommunity.platform.billing.dto;

import com.smartcommunity.platform.billing.PaymentChannel;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PayBillRequest {

    @NotNull(message = "支付渠道不能为空")
    private PaymentChannel channel;
}
