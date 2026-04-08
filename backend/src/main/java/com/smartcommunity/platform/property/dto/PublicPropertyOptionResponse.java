package com.smartcommunity.platform.property.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PublicPropertyOptionResponse {

    private String propertyCode;
    private String displayLabel;
    private String buildingName;
    private String unitNo;
    private String roomNo;
    private String ownerName;
    private String status;
}
