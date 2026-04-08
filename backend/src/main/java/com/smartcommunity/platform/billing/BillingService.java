package com.smartcommunity.platform.billing;

import com.smartcommunity.platform.billing.dto.BillGenerationResponse;
import com.smartcommunity.platform.billing.dto.ChargeItemUpsertRequest;
import com.smartcommunity.platform.billing.dto.GenerateBillsRequest;
import com.smartcommunity.platform.billing.dto.PayBillRequest;
import com.smartcommunity.platform.billing.dto.PaymentOrderResponse;
import com.smartcommunity.platform.billing.dto.PaymentRecordResponse;
import com.smartcommunity.platform.billing.dto.StaffBillingInfoResponse;
import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.property.PropertyStatus;
import com.smartcommunity.platform.property.PropertyUnit;
import com.smartcommunity.platform.property.PropertyUnitRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BillingService {

    private static final DateTimeFormatter BILL_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final BillRepository billRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final PaymentGatewayService paymentGatewayService;
    private final ChargeItemRepository chargeItemRepository;
    private final PropertyUnitRepository propertyUnitRepository;

    public List<Bill> listAllBills() {
        return billRepository.findAll()
            .stream()
            .sorted(
                Comparator.comparing(Bill::getDueDate).reversed()
                    .thenComparing(Bill::getCreatedAt, Comparator.reverseOrder())
            )
            .collect(Collectors.toList());
    }

    public List<Bill> listOwnerBills(String propertyCode) {
        return billRepository.findByPropertyCodeOrderByDueDateDesc(propertyCode);
    }

    public StaffBillingInfoResponse getStaffBillingInfo(String propertyCode) {
        PropertyUnit property = propertyUnitRepository.findByPropertyCode(propertyCode)
            .orElseThrow(() -> new BusinessException("\u623f\u5c4b\u4e0d\u5b58\u5728"));

        List<Bill> bills = billRepository.findByPropertyCodeOrderByDueDateDesc(propertyCode);
        List<PaymentRecordResponse> paymentRecords = listOwnerPaymentRecords(propertyCode);

        long unpaidBillCount = bills.stream()
            .filter(bill -> bill.getStatus() == BillStatus.UNPAID || bill.getStatus() == BillStatus.OVERDUE)
            .count();
        long paidBillCount = bills.stream().filter(bill -> bill.getStatus() == BillStatus.PAID).count();
        long refundedBillCount = bills.stream().filter(bill -> bill.getStatus() == BillStatus.REFUNDED).count();

        BigDecimal totalBillAmount = sumBillAmount(
            bills.stream()
                .filter(bill -> bill.getStatus() != BillStatus.REFUNDED)
                .collect(Collectors.toList())
        );
        BigDecimal unpaidAmount = sumBillAmount(
            bills.stream()
                .filter(bill -> bill.getStatus() == BillStatus.UNPAID || bill.getStatus() == BillStatus.OVERDUE)
                .collect(Collectors.toList())
        );
        BigDecimal paidAmount = sumBillAmount(
            bills.stream()
                .filter(bill -> bill.getStatus() == BillStatus.PAID)
                .collect(Collectors.toList())
        );
        BigDecimal refundedAmount = sumBillAmount(
            bills.stream()
                .filter(bill -> bill.getStatus() == BillStatus.REFUNDED)
                .collect(Collectors.toList())
        );

        return new StaffBillingInfoResponse(
            property,
            bills,
            paymentRecords,
            bills.size(),
            unpaidBillCount,
            paidBillCount,
            refundedBillCount,
            totalBillAmount,
            unpaidAmount,
            paidAmount,
            refundedAmount
        );
    }

    public List<ChargeItem> listChargeItems() {
        return chargeItemRepository.findAllByOrderByActiveDescCreatedAtDesc();
    }

    @Transactional
    public ChargeItem createChargeItem(ChargeItemUpsertRequest request) {
        ChargeItem chargeItem = new ChargeItem();
        applyChargeItem(chargeItem, request);
        chargeItem.setItemCode(generateChargeItemCode());
        return chargeItemRepository.save(chargeItem);
    }

    @Transactional
    public ChargeItem updateChargeItem(Long id, ChargeItemUpsertRequest request) {
        ChargeItem chargeItem = chargeItemRepository.findById(id)
            .orElseThrow(() -> new BusinessException("\u6536\u8d39\u9879\u76ee\u4e0d\u5b58\u5728"));
        applyChargeItem(chargeItem, request);
        return chargeItemRepository.save(chargeItem);
    }

    @Transactional
    public void deleteChargeItem(Long id) {
        ChargeItem chargeItem = chargeItemRepository.findById(id)
            .orElseThrow(() -> new BusinessException("\u6536\u8d39\u9879\u76ee\u4e0d\u5b58\u5728"));
        chargeItemRepository.delete(chargeItem);
    }

    @Transactional
    public BillGenerationResponse generateBills(GenerateBillsRequest request) {
        ChargeItem chargeItem = chargeItemRepository.findById(request.getChargeItemId())
            .orElseThrow(() -> new BusinessException("\u6536\u8d39\u9879\u76ee\u4e0d\u5b58\u5728"));

        BigDecimal amount = request.getAmount() != null ? request.getAmount() : chargeItem.getDefaultAmount();
        List<PropertyUnit> targetProperties = resolveTargetProperties(chargeItem, request.getPropertyCodes());
        List<Bill> generatedBills = new ArrayList<Bill>();

        for (PropertyUnit property : targetProperties) {
            if (billRepository.existsByPropertyCodeAndCategoryAndDueDate(
                property.getPropertyCode(),
                chargeItem.getCategory(),
                request.getDueDate()
            )) {
                continue;
            }

            Bill bill = Bill.builder()
                .billNo(generateBillNo())
                .propertyCode(property.getPropertyCode())
                .payerName(property.getOwnerName())
                .category(chargeItem.getCategory())
                .amount(amount)
                .dueDate(request.getDueDate())
                .status(resolveBillStatus(request.getDueDate()))
                .build();
            generatedBills.add(billRepository.save(bill));
        }

        return new BillGenerationResponse(chargeItem.getItemName(), generatedBills.size(), generatedBills);
    }

    public List<PaymentRecordResponse> listAllPaymentRecords() {
        return toPaymentRecordResponses(paymentRecordRepository.findAllByOrderByCreatedAtDesc());
    }

    public List<PaymentRecordResponse> listOwnerPaymentRecords(String propertyCode) {
        List<String> billNos = billRepository.findByPropertyCodeOrderByDueDateDesc(propertyCode)
            .stream()
            .map(Bill::getBillNo)
            .collect(Collectors.toList());
        if (billNos.isEmpty()) {
            return List.of();
        }
        return toPaymentRecordResponses(paymentRecordRepository.findByBillNoInOrderByCreatedAtDesc(billNos));
    }

    @Transactional
    public PaymentOrderResponse payOwnerBill(String propertyCode, Long billId, PayBillRequest request) {
        Bill bill = billRepository.findByIdAndPropertyCode(billId, propertyCode)
            .orElseThrow(() -> new BusinessException("\u8d26\u5355\u4e0d\u5b58\u5728"));
        if (bill.getStatus() == BillStatus.PAID) {
            throw new BusinessException("\u8d26\u5355\u5df2\u652f\u4ed8");
        }
        if (bill.getStatus() == BillStatus.REFUNDED) {
            throw new BusinessException("\u5df2\u9000\u6b3e\u8d26\u5355\u4e0d\u80fd\u91cd\u590d\u652f\u4ed8");
        }

        String paymentNo = "PAY" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        PaymentOrderResponse response = paymentGatewayService.createOrder(
            paymentNo,
            request.getChannel(),
            bill.getAmount(),
            bill.getBillNo()
        );

        paymentRecordRepository.save(
            PaymentRecord.builder()
                .paymentNo(paymentNo)
                .billNo(bill.getBillNo())
                .amount(bill.getAmount())
                .channel(request.getChannel())
                .status(PaymentStatus.CREATED)
                .thirdTradeNo("SANDBOX-" + paymentNo)
                .build()
        );

        return response;
    }

    @Transactional
    public PaymentRecordResponse confirmOwnerSandboxPayment(String propertyCode, String paymentNo) {
        PaymentRecord paymentRecord = paymentRecordRepository.findByPaymentNo(paymentNo)
            .orElseThrow(() -> new BusinessException("\u652f\u4ed8\u5355\u4e0d\u5b58\u5728"));

        Bill bill = billRepository.findByBillNo(paymentRecord.getBillNo())
            .orElseThrow(() -> new BusinessException("\u5173\u8054\u8d26\u5355\u4e0d\u5b58\u5728"));

        if (!propertyCode.equals(bill.getPropertyCode())) {
            throw new BusinessException("\u53ea\u80fd\u64cd\u4f5c\u5f53\u524d\u623f\u5c4b\u7684\u652f\u4ed8\u8d26\u5355");
        }

        if (paymentRecord.getStatus() == PaymentStatus.SUCCESS) {
            return toPaymentRecordResponses(List.of(paymentRecord)).get(0);
        }

        if (paymentRecord.getStatus() != PaymentStatus.CREATED) {
            throw new BusinessException("\u5f53\u524d\u652f\u4ed8\u5355\u72b6\u6001\u4e0d\u652f\u6301\u786e\u8ba4\u652f\u4ed8");
        }

        if (bill.getStatus() == BillStatus.REFUNDED) {
            throw new BusinessException("\u5df2\u9000\u6b3e\u8d26\u5355\u4e0d\u80fd\u518d\u6b21\u786e\u8ba4\u652f\u4ed8");
        }

        paymentRecord.setStatus(PaymentStatus.SUCCESS);
        paymentRecordRepository.save(paymentRecord);

        bill.setStatus(BillStatus.PAID);
        bill.setPaymentChannel(paymentRecord.getChannel());
        bill.setPaidAt(LocalDateTime.now());
        billRepository.save(bill);

        return toPaymentRecordResponses(List.of(paymentRecord)).get(0);
    }

    @Transactional
    public Bill refundBill(Long billId) {
        Bill bill = billRepository.findById(billId).orElseThrow(() -> new BusinessException("\u8d26\u5355\u4e0d\u5b58\u5728"));
        if (bill.getStatus() != BillStatus.PAID) {
            throw new BusinessException("\u53ea\u6709\u5df2\u652f\u4ed8\u8d26\u5355\u652f\u6301\u9000\u6b3e");
        }

        PaymentRecord paymentRecord = paymentRecordRepository.findTopByBillNoOrderByCreatedAtDesc(bill.getBillNo())
            .orElseThrow(() -> new BusinessException("\u652f\u4ed8\u8bb0\u5f55\u4e0d\u5b58\u5728"));

        paymentRecord.setStatus(PaymentStatus.REFUNDED);
        paymentRecordRepository.save(paymentRecord);

        bill.setStatus(BillStatus.REFUNDED);
        bill.setPaidAt(LocalDateTime.now());
        return billRepository.save(bill);
    }

    private void applyChargeItem(ChargeItem chargeItem, ChargeItemUpsertRequest request) {
        chargeItem.setItemName(request.getItemName().trim());
        chargeItem.setCategory(request.getCategory());
        chargeItem.setDefaultAmount(request.getDefaultAmount());
        chargeItem.setActive(Boolean.TRUE.equals(request.getActive()));
        chargeItem.setTargetPropertyStatus(request.getTargetPropertyStatus());
        chargeItem.setDescription(request.getDescription());
    }

    private List<PropertyUnit> resolveTargetProperties(ChargeItem chargeItem, List<String> propertyCodes) {
        List<PropertyUnit> properties;
        if (propertyCodes != null && !propertyCodes.isEmpty()) {
            properties = propertyUnitRepository.findByPropertyCodeIn(propertyCodes);
            if (properties.size() != propertyCodes.size()) {
                throw new BusinessException("\u90e8\u5206\u623f\u5c4b\u7f16\u7801\u4e0d\u5b58\u5728");
            }
        } else {
            properties = propertyUnitRepository.findAll();
        }

        PropertyStatus targetStatus = chargeItem.getTargetPropertyStatus();
        if (targetStatus == null) {
            return properties;
        }

        return properties.stream()
            .filter(property -> targetStatus == property.getStatus())
            .collect(Collectors.toList());
    }

    private BillStatus resolveBillStatus(LocalDate dueDate) {
        return dueDate.isBefore(LocalDate.now()) ? BillStatus.OVERDUE : BillStatus.UNPAID;
    }

    private List<PaymentRecordResponse> toPaymentRecordResponses(List<PaymentRecord> paymentRecords) {
        List<String> billNos = paymentRecords.stream().map(PaymentRecord::getBillNo).distinct().collect(Collectors.toList());
        Map<String, Bill> billMap = new HashMap<String, Bill>();
        if (!billNos.isEmpty()) {
            billMap = billRepository.findByBillNoInOrderByCreatedAtDesc(billNos)
                .stream()
                .collect(Collectors.toMap(Bill::getBillNo, bill -> bill, (left, right) -> left));
        }

        List<PaymentRecordResponse> responses = new ArrayList<PaymentRecordResponse>();
        for (PaymentRecord paymentRecord : paymentRecords) {
            Bill bill = billMap.get(paymentRecord.getBillNo());
            responses.add(new PaymentRecordResponse(
                paymentRecord.getId(),
                paymentRecord.getPaymentNo(),
                paymentRecord.getBillNo(),
                bill != null ? bill.getPropertyCode() : "",
                bill != null ? bill.getPayerName() : "",
                bill != null ? bill.getCategory() : null,
                paymentRecord.getAmount(),
                paymentRecord.getChannel(),
                paymentRecord.getStatus(),
                paymentRecord.getThirdTradeNo(),
                paymentRecord.getCreatedAt(),
                paymentRecord.getUpdatedAt()
            ));
        }
        return responses;
    }

    private String generateChargeItemCode() {
        String candidate;
        do {
            candidate = "CHARGE" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (chargeItemRepository.existsByItemCode(candidate));
        return candidate;
    }

    private BigDecimal sumBillAmount(List<Bill> bills) {
        return bills.stream()
            .map(Bill::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String generateBillNo() {
        return "BILL" + LocalDateTime.now().format(BILL_NO_FORMATTER)
            + UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
    }
}
