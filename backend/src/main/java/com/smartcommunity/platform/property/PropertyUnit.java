package com.smartcommunity.platform.property;

import com.smartcommunity.platform.common.model.BaseEntity;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "property_unit")
public class PropertyUnit extends BaseEntity {

    @Column(nullable = false, unique = true, length = 32)
    private String propertyCode;

    @Column(nullable = false, length = 32)
    private String buildingName;

    @Column(nullable = false, length = 16)
    private String unitNo;

    @Column(nullable = false, length = 16)
    private String roomNo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal area;

    @Column(nullable = false, length = 64)
    private String ownerName;

    @Column(length = 32)
    private String ownerPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PropertyStatus status;
}

