package com.smartcommunity.platform.billing;

import com.smartcommunity.platform.billing.dto.PaymentOrderResponse;
import java.math.BigDecimal;

public interface PaymentGatewayService {

    PaymentOrderResponse createOrder(String paymentNo, PaymentChannel channel, BigDecimal amount, String subject);
}

