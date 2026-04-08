package com.smartcommunity.platform.workorder;

import com.smartcommunity.platform.common.model.BaseEntity;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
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
@Table(name = "work_order")
public class WorkOrder extends BaseEntity {

    @Column(nullable = false, unique = true, length = 32)
    private String orderNo;

    @Column(nullable = false, length = 32)
    private String propertyCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private WorkOrderType type;

    @Column(nullable = false, length = 128)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 64)
    private String reporterName;

    @Column(length = 64)
    private String reporterUsername;

    @Column(length = 64)
    private String assigneeName;

    @Column(length = 32)
    private String contactPhone;

    @Column(length = 1000)
    private String attachments;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private WorkOrderStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private WorkOrderPriority priority;

    private LocalDateTime acceptedAt;

    private LocalDateTime completedAt;

    private Integer satisfactionScore;

    @Column(length = 500)
    private String feedback;
}

