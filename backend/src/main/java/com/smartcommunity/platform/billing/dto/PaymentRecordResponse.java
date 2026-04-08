package com.smartcommunity.platform.billing.dto;

import com.smartcommunity.platform.billing.BillCategory;
import com.smartcommunity.platform.billing.PaymentChannel;
import com.smartcommunity.platform.billing.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRecordResponse {

    private Long id;
    private String paymentNo;
    private String billNo;
    private String propertyCode;
    private String payerName;
    private BillCategory category;
    private BigDecimal amount;
    private PaymentChannel channel;
    private PaymentStatus status;
    private String thirdTradeNo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
