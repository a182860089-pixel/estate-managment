package com.smartcommunity.platform.billing;

import com.smartcommunity.platform.common.model.BaseEntity;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
@Table(name = "bill")
public class Bill extends BaseEntity {

    @Column(nullable = false, unique = true, length = 32)
    private String billNo;

    @Column(nullable = false, length = 32)
    private String propertyCode;

    @Column(nullable = false, length = 64)
    private String payerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BillCategory category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private BillStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private PaymentChannel paymentChannel;

    private LocalDateTime paidAt;
}

