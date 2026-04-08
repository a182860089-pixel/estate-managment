package com.smartcommunity.platform.property.dto;

import com.smartcommunity.platform.property.PropertyUnit;
import com.smartcommunity.platform.property.ResidentProfile;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffOwnerInfoResponse {

    private PropertyUnit property;
    private List<ResidentProfile> residents;
}
