package com.smartcommunity.platform.workorder;

import com.smartcommunity.platform.common.model.BaseEntity;
import com.smartcommunity.platform.user.UserRole;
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
@Table(name = "work_order_log")
public class WorkOrderLog extends BaseEntity {

    @Column(nullable = false)
    private Long workOrderId;

    @Column(nullable = false, length = 32)
    private String action;

    @Column(nullable = false, length = 64)
    private String operatorName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserRole operatorRole;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private WorkOrderStatus statusBefore;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private WorkOrderStatus statusAfter;

    @Column(length = 500)
    private String remark;
}
