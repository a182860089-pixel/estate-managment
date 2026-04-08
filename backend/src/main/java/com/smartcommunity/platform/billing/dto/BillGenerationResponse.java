package com.smartcommunity.platform.billing.dto;

import com.smartcommunity.platform.billing.Bill;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillGenerationResponse {

    private String chargeItemName;
    private int generatedCount;
    private List<Bill> generatedBills;
}
