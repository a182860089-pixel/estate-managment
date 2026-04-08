package com.smartcommunity.platform.billing;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillRepository extends JpaRepository<Bill, Long> {

    boolean existsByPropertyCodeAndCategoryAndDueDate(String propertyCode, BillCategory category, java.time.LocalDate dueDate);

    long countByPropertyCode(String propertyCode);

    List<Bill> findByPropertyCodeOrderByDueDateDesc(String propertyCode);

    List<Bill> findByBillNoInOrderByCreatedAtDesc(List<String> billNos);

    Optional<Bill> findByBillNo(String billNo);

    Optional<Bill> findByIdAndPropertyCode(Long id, String propertyCode);
}

