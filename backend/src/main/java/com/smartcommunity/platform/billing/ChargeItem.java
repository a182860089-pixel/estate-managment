package com.smartcommunity.platform.billing;

import com.smartcommunity.platform.common.model.BaseEntity;
import com.smartcommunity.platform.property.PropertyStatus;
import java.math.BigDecimal;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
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
@Table(name = "charge_item")
public class ChargeItem extends BaseEntity {

    @Column(nullable = false, unique = true, length = 32)
    private String itemCode;

    @Column(nullable = false, length = 64)
    private String itemName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BillCategory category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal defaultAmount;

    @Column(nullable = false)
    private Boolean active;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private PropertyStatus targetPropertyStatus;

    @Column(length = 255)
    private String description;
}
