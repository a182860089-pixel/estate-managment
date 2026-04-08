package com.smartcommunity.platform.billing.dto;

import com.smartcommunity.platform.billing.PaymentChannel;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrderResponse {

    private String paymentNo;
    private PaymentChannel channel;
    private BigDecimal amount;
    private String payUrl;
    private String qrCodeContent;
    private LocalDateTime expireAt;
}
