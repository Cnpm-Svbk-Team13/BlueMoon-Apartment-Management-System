package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.InvoiceSummaryView;
import com.bluemoon.bfms.dto.PaymentForm;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.PaymentStatus;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/** Gạch nợ phí bắt buộc tại quầy theo #107 / US-007. */
@Service
public class PaymentService {
    private final InvoiceRepository invoices;
    private final InvoiceItemRepository items;
    private final ReceiptRepository receipts;
    private final AuditLogRepository audits;
    private final UserRepository users;

    public PaymentService(InvoiceRepository invoices, InvoiceItemRepository items,
            ReceiptRepository receipts, AuditLogRepository audits, UserRepository users) {
        this.invoices = invoices;
        this.items = items;
        this.receipts = receipts;
        this.audits = audits;
        this.users = users;
    }

    /**
     * Cập nhật hóa đơn, lưu phiếu và ghi audit trong cùng giao dịch.
     *
     * @param invoiceId ID hóa đơn bắt buộc
     * @param form phiên bản khách đã thấy, phương thức và tên người nộp
     * @param actorId ID người thu từ principal
     * @param ip địa chỉ kết nối để ghi audit
     * @return mã phiếu thu đã lưu
     * @throws IllegalArgumentException nếu dữ liệu thanh toán không hợp lệ
     * @throws AccessDeniedException nếu tài khoản không có quyền thu
     * @throws NoSuchElementException nếu không tìm thấy hóa đơn
     * @throws ObjectOptimisticLockingFailureException nếu hóa đơn đã thay đổi hoặc đã thu
     */
    @Transactional(rollbackFor = Exception.class)
    public String payInvoice(Long invoiceId, PaymentForm form, Long actorId, String ip) {
        User actor = requireCashier(actorId);
        if (invoiceId == null || invoiceId <= 0 || form == null
                || form.getExpectedVersion() == null || form.getExpectedVersion() < 0
                || form.getPaymentMethod() == null || form.getPayerName() == null
                || form.getPayerName().isBlank() || form.getPayerName().strip().length() > 100
                || (ip != null && ip.length() > 50)) {
            throw new IllegalArgumentException("Thông tin thanh toán không hợp lệ.");
        }

        Invoice invoice = invoices.findById(invoiceId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy hóa đơn."));
        if (!form.getExpectedVersion().equals(invoice.getVersion())
                || invoice.getPaymentStatus() != PaymentStatus.UNPAID) {
            throw new ObjectOptimisticLockingFailureException(Invoice.class, invoiceId);
        }

        invoice.markPaid(actor, OffsetDateTime.now(ZoneOffset.UTC));
        // Hibernate kiểm tra WHERE id = ? AND version = ? trước khi chèn phiếu thu.
        invoices.flush();
        String receiptCode = "REC-INV-" + invoiceId;
        receipts.save(Receipt.forMandatoryInvoice(receiptCode, invoice, form.getPayerName().strip(),
                invoice.getTotalAmount(), form.getPaymentMethod(), actor));
        audits.save(new AuditLog(actor, "PAY_INVOICE", "Invoice", invoiceId,
                "Receipt " + receiptCode, ip));
        return receiptCode;
    }

    /**
     * Tìm hóa đơn theo mã căn và nạp mã phiếu của hóa đơn đã nộp theo lô.
     *
     * @param query một phần mã căn
     * @param actorId ID tài khoản từ principal
     * @return hóa đơn chưa nộp, hóa đơn đã nộp và tổng nợ theo ID căn
     * @throws AccessDeniedException nếu tài khoản không có quyền thu
     */
    @Transactional(readOnly = true)
    public CashierSearchResult searchInvoices(String query, Long actorId) {
        requireCashier(actorId);
        if (query == null || query.isBlank()) {
            return new CashierSearchResult(List.of(), List.of(), Map.of());
        }
        List<Invoice> matches = invoices
                .findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(
                        query.strip());
        if (matches.isEmpty()) {
            return new CashierSearchResult(List.of(), List.of(), Map.of());
        }
        var details = items.findAllByInvoice_IdInOrderByInvoice_IdAscIdAsc(
                        matches.stream().map(Invoice::getId).toList()).stream()
                .collect(Collectors.groupingBy(item -> item.getInvoice().getId(),
                        Collectors.mapping(BillingService::toItemView, Collectors.toList())));
        List<Long> paidIds = matches.stream().filter(invoice -> invoice.getPaymentStatus() == PaymentStatus.PAID)
                .map(Invoice::getId).toList();
        Map<Long, String> receiptCodes = paidIds.isEmpty() ? Map.of()
                : receipts.findCodesByInvoiceIds(paidIds, ReceiptType.MANDATORY_FEE).stream()
                        .collect(Collectors.toMap(ReceiptRepository.InvoiceReceiptCode::getInvoiceId,
                                ReceiptRepository.InvoiceReceiptCode::getReceiptCode));
        var byStatus = matches.stream()
                .map(invoice -> BillingService.toInvoiceView(invoice,
                        details.getOrDefault(invoice.getId(), List.of()), receiptCodes.get(invoice.getId())))
                .collect(Collectors.groupingBy(InvoiceSummaryView::paymentStatus, Collectors.toUnmodifiableList()));
        var unpaid = byStatus.getOrDefault(PaymentStatus.UNPAID, List.of());
        Map<Long, BigDecimal> totals = unpaid.stream().collect(Collectors.toUnmodifiableMap(
                InvoiceSummaryView::apartmentId, InvoiceSummaryView::totalAmount, BigDecimal::add));
        return new CashierSearchResult(unpaid, byStatus.getOrDefault(PaymentStatus.PAID, List.of()), totals);
    }

    /**
     * Kiểm tra quyền quầy theo trạng thái tài khoản hiện tại.
     *
     * @param actorId ID từ phiên đăng nhập
     * @return tài khoản đang hoạt động có quyền thu
     * @throws AccessDeniedException nếu phiên thiếu danh tính hoặc tài khoản không có quyền
     */
    User requireCashier(Long actorId) {
        if (actorId == null) {
            throw new AccessDeniedException("Cần tài khoản quầy thu.");
        }
        return users.findById(actorId).filter(User::isActive)
                .filter(user -> switch (user.getRole()) {
                    case ROLE_ADMIN, ROLE_ACCOUNTANT, ROLE_CASHIER -> true;
                    case ROLE_RESIDENT -> false;
                })
                .orElseThrow(() -> new AccessDeniedException("Cần tài khoản quầy thu."));
    }

    public record CashierSearchResult(List<InvoiceSummaryView> unpaidInvoices, List<InvoiceSummaryView> paidInvoices,
            Map<Long, BigDecimal> totalsByApartment) {
    }
}
