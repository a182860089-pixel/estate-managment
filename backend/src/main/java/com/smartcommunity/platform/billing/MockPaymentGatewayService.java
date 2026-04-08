package com.smartcommunity.platform.billing;

import com.smartcommunity.platform.billing.dto.PaymentOrderResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class MockPaymentGatewayService implements PaymentGatewayService {

    @Override
    public PaymentOrderResponse createOrder(String paymentNo, PaymentChannel channel, BigDecimal amount, String subject) {
        String prefix = channel == PaymentChannel.WECHAT ? "wxp://sandbox/" : "alipay://sandbox/";
        return new PaymentOrderResponse(
            paymentNo,
            channel,
            amount,
            prefix + paymentNo,
            "sandbox://" + subject + "/" + paymentNo,
            LocalDateTime.now().plusMinutes(15)
        );
    }
}

