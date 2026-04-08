package com.smartcommunity.platform.config;

import com.smartcommunity.platform.property.PropertyStatus;
import com.smartcommunity.platform.property.PropertyUnit;
import com.smartcommunity.platform.property.PropertyUnitRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class PropertyRegistrationDataInitializer {

    @Bean
    public CommandLineRunner seedRegistrationPropertyOptions(PropertyUnitRepository propertyUnitRepository) {
        return args -> List.of(
            property("A-1-101", "A栋", "1单元", "101", "128.50", "王业主", "13800000003", PropertyStatus.OCCUPIED),
            property("A-1-102", "A栋", "1单元", "102", "96.30", "李女士", "13800000004", PropertyStatus.RENTED),
            property("A-1-103", "A栋", "1单元", "103", "96.30", "赵先生", "13800000008", PropertyStatus.OCCUPIED),
            property("A-1-104", "A栋", "1单元", "104", "96.30", "孙女士", "13800000009", PropertyStatus.VACANT),
            property("A-2-201", "A栋", "2单元", "201", "118.00", "周先生", "13800000010", PropertyStatus.OCCUPIED),
            property("A-2-202", "A栋", "2单元", "202", "118.00", "吴女士", "13800000011", PropertyStatus.VACANT),
            property("A-2-203", "A栋", "2单元", "203", "118.00", "郑先生", "13800000012", PropertyStatus.RENTED),
            property("B-1-101", "B栋", "1单元", "101", "109.80", "冯女士", "13800000013", PropertyStatus.OCCUPIED),
            property("B-1-102", "B栋", "1单元", "102", "109.80", "陈先生", "13800000014", PropertyStatus.VACANT),
            property("B-2-201", "B栋", "2单元", "201", "110.00", "张先生", "13800000005", PropertyStatus.VACANT),
            property("B-2-202", "B栋", "2单元", "202", "110.00", "褚女士", "13800000015", PropertyStatus.OCCUPIED),
            property("B-2-203", "B栋", "2单元", "203", "110.00", "卫先生", "13800000016", PropertyStatus.RENTED),
            property("C-1-101", "C栋", "1单元", "101", "89.60", "蒋女士", "13800000017", PropertyStatus.OCCUPIED),
            property("C-1-102", "C栋", "1单元", "102", "89.60", "沈先生", "13800000018", PropertyStatus.VACANT),
            property("C-2-201", "C栋", "2单元", "201", "132.40", "韩先生", "13800000019", PropertyStatus.OCCUPIED),
            property("C-2-202", "C栋", "2单元", "202", "132.40", "杨女士", "13800000020", PropertyStatus.RENTED)
        ).forEach(property -> {
            if (!propertyUnitRepository.findByPropertyCode(property.getPropertyCode()).isPresent()) {
                propertyUnitRepository.save(property);
            }
        });
    }

    private PropertyUnit property(
        String propertyCode,
        String buildingName,
        String unitNo,
        String roomNo,
        String area,
        String ownerName,
        String ownerPhone,
        PropertyStatus status
    ) {
        return PropertyUnit.builder()
            .propertyCode(propertyCode)
            .buildingName(buildingName)
            .unitNo(unitNo)
            .roomNo(roomNo)
            .area(new BigDecimal(area))
            .ownerName(ownerName)
            .ownerPhone(ownerPhone)
            .status(status)
            .build();
    }
}
