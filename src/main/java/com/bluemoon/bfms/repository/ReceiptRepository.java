package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.ReceiptType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Truy vấn chứng từ biên lai thu phí và xác nhận quỹ trong bảng {@code receipts} (US-007, US-009).
 */
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    /** Nạp phiếu tự nguyện cùng quỹ và căn hộ để dựng PDF. */
    @EntityGraph(attributePaths = {"fundContribution.fund", "fundContribution.apartment", "issuedBy"})
    Optional<Receipt> findByReceiptCodeAndReceiptType(String receiptCode, ReceiptType receiptType);
    /** Nạp mã phiếu theo lô để trang quầy tải lại phiếu của các hóa đơn đã nộp. */
    @Query("""
            select r.invoice.id as invoiceId, r.receiptCode as receiptCode
            from Receipt r
            where r.invoice.id in :invoiceIds and r.receiptType = :type
            """)
    List<InvoiceReceiptCode> findCodesByInvoiceIds(
            @Param("invoiceIds") Collection<Long> invoiceIds, @Param("type") ReceiptType type);

    interface InvoiceReceiptCode {
        Long getInvoiceId();
        String getReceiptCode();
    }

    /** Nạp mã phiếu xác nhận quỹ tự nguyện theo lô phục vụ đối soát báo cáo (#P33 / US-010). */
    @Query("""
            select r.fundContribution.id as fundContributionId, r.receiptCode as receiptCode
            from Receipt r
            where r.fundContribution.id in :contributionIds and r.receiptType = :type
            """)
    List<FundReceiptCode> findCodesByFundContributionIds(
            @Param("contributionIds") Collection<Long> contributionIds, @Param("type") ReceiptType type);

    interface FundReceiptCode {
        Long getFundContributionId();
        String getReceiptCode();
    }

    /**
     * Kiểm tra mã biên lai đã tồn tại hay chưa.
     *
     * <p>Truy vấn tương đương: {@code SELECT COUNT(*) > 0 FROM receipts WHERE receipt_code = ?1}.</p>
     *
     * @param receiptCode mã biên lai chuẩn hóa chữ hoa
     * @return {@code true} nếu đã tồn tại
     */
    boolean existsByReceiptCode(String receiptCode);

    /**
     * Tìm biên lai theo mã biên lai duy nhất.
     *
     * <p>Truy vấn tương đương: {@code SELECT * FROM receipts WHERE receipt_code = ?1}.</p>
     *
     * @param receiptCode mã biên lai chuẩn hóa chữ hoa
     * @return biên lai nếu tìm thấy
     */
    @EntityGraph(attributePaths = {"invoice", "issuedBy"})
    Optional<Receipt> findByReceiptCode(String receiptCode);

    /**
     * Tìm biên lai gạch nợ ứng với một hóa đơn phí bắt buộc.
     *
     * <p>Truy vấn tương đương: {@code SELECT * FROM receipts WHERE invoice_id = ?1}.</p>
     *
     * @param invoiceId ID hóa đơn
     * @return biên lai nếu hóa đơn đã được thu tiền
     */
    @EntityGraph(attributePaths = {"invoice", "issuedBy"})
    Optional<Receipt> findByInvoice_Id(Long invoiceId);

    /**
     * Liệt kê biên lai theo phân loại (bắt buộc hoặc tự nguyện) mới nhất trước.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT * FROM receipts WHERE receipt_type = ?1 ORDER BY issued_at DESC, id DESC}.</p>
     *
     * @param receiptType phân loại biên lai
     * @return danh sách biên lai theo loại
     */
    @EntityGraph(attributePaths = {"invoice", "issuedBy"})
    List<Receipt> findAllByReceiptTypeOrderByIssuedAtDescIdDesc(ReceiptType receiptType);
}
