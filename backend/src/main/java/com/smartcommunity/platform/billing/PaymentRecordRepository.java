package com.smartcommunity.platform.billing;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {

    List<PaymentRecord> findAllByOrderByCreatedAtDesc();

    List<PaymentRecord> findByBillNoInOrderByCreatedAtDesc(List<String> billNos);

    Optional<PaymentRecord> findByPaymentNo(String paymentNo);

    Optional<PaymentRecord> findTopByBillNoOrderByCreatedAtDesc(String billNo);
}

