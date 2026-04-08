package com.smartcommunity.platform.billing.dto;

import com.smartcommunity.platform.billing.Bill;
import com.smartcommunity.platform.property.PropertyUnit;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffBillingInfoResponse {

    private PropertyUnit property;
    private List<Bill> bills;
    private List<PaymentRecordResponse> paymentRecords;
    private long totalBillCount;
    private long unpaidBillCount;
    private long paidBillCount;
    private long refundedBillCount;
    private BigDecimal totalBillAmount;
    private BigDecimal unpaidAmount;
    private BigDecimal paidAmount;
    private BigDecimal refundedAmount;
}
