package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.InvoiceItemView;
import com.bluemoon.bfms.dto.InvoiceSummaryView;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Nghiệp vụ lập bảng kê phí bắt buộc hàng tháng cho #P21 / US-006. */
@Service
public class BillingService {
    private static final BigDecimal MAX_INVOICE_AMOUNT = new BigDecimal("9999999999.99");

    private final ApartmentRepository apartmentRepository;
    private final FeeTypeRepository feeTypeRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public BillingService(
            ApartmentRepository apartmentRepository,
            FeeTypeRepository feeTypeRepository,
            InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository,
            AuditLogRepository auditLogRepository,
            UserRepository userRepository) {
        this.apartmentRepository = apartmentRepository;
        this.feeTypeRepository = feeTypeRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    /**
     * Lập bảng kê với hạn nộp mặc định là ngày cuối kỳ.
     *
     * @param month tháng kỳ thu
     * @param year năm kỳ thu
     * @param actorId ID tài khoản thực hiện
     * @param ipAddress IP client tùy chọn
     * @return kết quả tổng hợp của batch
     */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public BillingResult generateMonthlyInvoices(
            Integer month, Integer year, Long actorId, String ipAddress) {
        validatePeriod(month, year);
        return generateMonthlyInvoices(month, year, YearMonth.of(year, month).atEndOfMonth(), actorId, ipAddress);
    }

    /**
     * Lập hóa đơn tháng và các dòng snapshot trong một transaction.
     *
     * @param month tháng kỳ thu
     * @param year năm kỳ thu
     * @param dueDate hạn thanh toán
     * @param actorId ID tài khoản thực hiện
     * @param ipAddress IP client tùy chọn
     * @return số tạo mới, số bỏ qua và các cảnh báo dữ liệu
     * @throws IllegalArgumentException nếu kỳ thu, hạn nộp hoặc actor không hợp lệ
     * @throws IllegalStateException nếu chưa có biểu phí đang hoạt động
     */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public BillingResult generateMonthlyInvoices(
            Integer month,
            Integer year,
            LocalDate dueDate,
            Long actorId,
            String ipAddress) {
        validatePeriod(month, year);
        if (dueDate == null) {
            throw new IllegalArgumentException("Hạn thanh toán không được để trống.");
        }
        if (actorId == null || actorId <= 0) {
            throw new IllegalArgumentException("Thiếu tài khoản thực hiện.");
        }

        List<FeeType> activeFees = feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc();
        if (activeFees.isEmpty()) {
            throw new IllegalStateException("Chưa có biểu phí đang hoạt động để lập bảng kê.");
        }

        int created = 0;
        int skipped = 0;
        List<String> warnings = new ArrayList<>();
        // Kiểm tra hóa đơn sau khi lấy khóa để thấy dữ liệu batch trước vừa commit.
        List<Apartment> apartments = apartmentRepository.findAllForBilling();

        for (Apartment apartment : apartments) {
            BigDecimal area = apartment.getAreaSqm();
            if (area == null || area.compareTo(BigDecimal.ZERO) <= 0) {
                warnings.add("Căn " + apartment.getRoomNumber() + " chưa có diện tích thông thủy hợp lệ.");
                continue;
            }
            if (invoiceRepository.existsByApartment_IdAndPeriodMonthAndPeriodYear(
                    apartment.getId(), month, year)) {
                skipped++;
                continue;
            }

            List<CalculatedItem> calculatedItems = calculateItems(area, activeFees);
            BigDecimal total = calculatedItems.stream()
                    .map(CalculatedItem::amount)
                    .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
            // Các dòng phí đều dương nên kiểm tra tổng cũng bao phủ giới hạn của từng dòng.
            if (total.compareTo(MAX_INVOICE_AMOUNT) > 0) {
                warnings.add("Căn " + apartment.getRoomNumber()
                        + " có tổng tiền vượt giới hạn lưu trữ. Chưa lập hóa đơn cho căn này.");
                continue;
            }
            Invoice invoice = invoiceRepository.saveAndFlush(new Invoice(
                    invoiceCode(year, month, apartment.getId()),
                    apartment,
                    month,
                    year,
                    area,
                    total,
                    dueDate));
            List<InvoiceItem> items = calculatedItems.stream()
                    .map(item -> new InvoiceItem(
                            invoice,
                            item.feeType(),
                            item.feeType().getFeeName(),
                            area,
                            item.feeType().getUnitPrice(),
                            item.amount()))
                    .toList();
            invoiceItemRepository.saveAll(items);
            created++;
        }

        AuditLog auditLog = new AuditLog(
                userRepository.getReferenceById(actorId),
                "GENERATE_MONTHLY",
                "Invoice",
                null,
                "Generated " + created + " invoices for " + year + "-" + String.format("%02d", month)
                        + "; skipped " + skipped + "; warnings " + warnings.size(),
                ipAddress);
        auditLogRepository.saveAndFlush(auditLog);
        return new BillingResult(created, skipped, List.copyOf(warnings));
    }

    /**
     * Lấy bảng kê của một kỳ và ghép chi tiết theo lô để tránh N+1.
     *
     * @param month tháng kỳ thu
     * @param year năm kỳ thu
     * @return read model hóa đơn của kỳ
     */
    @Transactional(readOnly = true)
    public List<InvoiceSummaryView> listInvoices(Integer month, Integer year) {
        validatePeriod(month, year);
        List<Invoice> invoices = invoiceRepository
                .findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(year, month);
        if (invoices.isEmpty()) {
            return List.of();
        }
        Collection<Long> invoiceIds = invoices.stream().map(Invoice::getId).toList();
        Map<Long, List<InvoiceItemView>> itemsByInvoice = new HashMap<>();
        for (InvoiceItem item : invoiceItemRepository
                .findAllByInvoice_IdInOrderByInvoice_IdAscIdAsc(invoiceIds)) {
            itemsByInvoice.computeIfAbsent(item.getInvoice().getId(), ignored -> new ArrayList<>())
                    .add(toItemView(item));
        }
        return invoices.stream()
                .map(invoice -> toInvoiceView(invoice, itemsByInvoice.getOrDefault(invoice.getId(), List.of()), null))
                .toList();
    }

    private List<CalculatedItem> calculateItems(BigDecimal area, List<FeeType> activeFees) {
        return activeFees.stream()
                .map(fee -> new CalculatedItem(
                        fee,
                        area.multiply(fee.getUnitPrice()).setScale(2, RoundingMode.HALF_UP)))
                .toList();
    }

    private String invoiceCode(Integer year, Integer month, Long apartmentId) {
        // Tách tiền tố khỏi mã INV cũ dựa trên mã căn có thể sửa.
        return String.format(Locale.ROOT, "BILL-%04d%02d-%d", year, month, apartmentId);
    }

    private void validatePeriod(Integer month, Integer year) {
        if (month == null || month < 1 || month > 12) {
            throw new IllegalArgumentException("Tháng kỳ thu phải từ 1 đến 12.");
        }
        if (year == null || year < 2020 || year > 2100) {
            throw new IllegalArgumentException("Năm kỳ thu phải từ 2020 đến 2100.");
        }
    }

    static InvoiceItemView toItemView(InvoiceItem item) {
        return new InvoiceItemView(
                item.getId(),
                item.getFeeType().getId(),
                item.getFeeType().getFeeCode(),
                item.getItemName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getAmount());
    }

    static InvoiceSummaryView toInvoiceView(Invoice invoice, List<InvoiceItemView> items, String receiptCode) {
        return new InvoiceSummaryView(
                invoice.getId(),
                invoice.getInvoiceCode(),
                invoice.getApartment().getId(),
                invoice.getApartment().getRoomNumber(),
                invoice.getApartment().getFloorNumber(),
                invoice.getPeriodMonth(),
                invoice.getPeriodYear(),
                invoice.getAreaSqmSnapshot(),
                invoice.getTotalAmount(),
                invoice.getPaymentStatus(),
                invoice.getDueDate(),
                invoice.getPaidAt(),
                invoice.getPaidBy() == null ? null : invoice.getPaidBy().getUsername(),
                invoice.getVersion(),
                receiptCode,
                List.copyOf(items));
    }

    /**
     * Kết quả tổng hợp một lần lập bảng kê.
     *
     * @param createdCount số hóa đơn tạo mới
     * @param skippedExistingCount số căn đã có hóa đơn cùng kỳ
     * @param warnings cảnh báo các căn chưa lập được hóa đơn do diện tích hoặc tổng tiền không hợp lệ
     */
    public record BillingResult(int createdCount, int skippedExistingCount, List<String> warnings) {
    }

    private record CalculatedItem(FeeType feeType, BigDecimal amount) {
    }
}
