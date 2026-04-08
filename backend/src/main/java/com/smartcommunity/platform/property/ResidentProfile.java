package com.smartcommunity.platform.property;

import com.smartcommunity.platform.common.model.BaseEntity;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import java.time.LocalDate;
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
@Table(name = "resident_profile")
public class ResidentProfile extends BaseEntity {

    @Column(nullable = false, length = 32)
    private String propertyCode;

    @Column(nullable = false, length = 64)
    private String residentName;

    @Column(length = 32)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ResidentType residentType;

    private LocalDate moveInDate;

    private LocalDate moveOutDate;

    @Column(length = 64)
    private String emergencyContact;

    @Column(length = 32)
    private String emergencyPhone;
}

