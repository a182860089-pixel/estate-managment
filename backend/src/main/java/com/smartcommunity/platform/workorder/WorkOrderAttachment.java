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
@Table(name = "work_order_attachment")
public class WorkOrderAttachment extends BaseEntity {

    @Column(nullable = false)
    private Long workOrderId;

    @Column(nullable = false, length = 255)
    private String fileName;

    @Column(nullable = false, length = 500)
    private String fileUrl;

    @Column(nullable = false, length = 64)
    private String uploaderName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserRole uploaderRole;
}
