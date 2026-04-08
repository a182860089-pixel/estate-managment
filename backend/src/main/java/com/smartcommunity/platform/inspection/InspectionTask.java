package com.smartcommunity.platform.inspection;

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
@Table(name = "inspection_task")
public class InspectionTask extends BaseEntity {

    @Column(nullable = false, unique = true, length = 32)
    private String taskNo;

    @Column(nullable = false, length = 128)
    private String taskName;

    @Column(nullable = false, length = 128)
    private String deviceName;

    @Column(nullable = false, length = 128)
    private String location;

    @Column(nullable = false, length = 64)
    private String inspectorName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private InspectionStatus status;

    private LocalDateTime scheduledAt;

    private LocalDateTime completedAt;

    @Column(length = 255)
    private String result;
}

