package com.smartcommunity.platform.dashboard.dto;

import com.smartcommunity.platform.notice.Notice;
import com.smartcommunity.platform.property.PropertyUnit;
import com.smartcommunity.platform.property.ResidentProfile;
import com.smartcommunity.platform.workorder.WorkOrder;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OwnerHomeResponse {

    private PropertyUnit property;
    private List<ResidentProfile> residents;
    private long unpaidBillCount;
    private BigDecimal unpaidAmount;
    private long pendingWorkOrderCount;
    private List<Notice> latestNotices;
    private List<Notice> notices;
    private List<WorkOrder> recentWorkOrders;
}
