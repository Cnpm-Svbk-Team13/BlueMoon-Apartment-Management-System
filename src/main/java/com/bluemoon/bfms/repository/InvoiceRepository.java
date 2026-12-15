package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.PaymentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Truy vấn hóa đơn phí bắt buộc hàng tháng trong bảng {@code invoices} (US-006, US-007, US-011).
 */
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    /**
     * Tra cứu cả hóa đơn đã nộp và chưa nộp theo mã căn tại quầy (US-007).
     *
     * @param roomNumberKeyword một phần mã căn
     * @return hóa đơn theo kỳ mới nhất trước, ổn định theo ID trong cùng kỳ
     */
    @EntityGraph(attributePaths = {"apartment", "paidBy"})
    List<Invoice> findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(
            String roomNumberKeyword);

    /**
     * Kiểm tra một căn hộ đã được phát sinh hóa đơn cho kỳ tháng/năm hay chưa.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT COUNT(*) > 0 FROM invoices WHERE apartment_id = ?1 AND period_month = ?2 AND period_year = ?3}.</p>
     *
     * @param apartmentId ID căn hộ
     * @param periodMonth tháng kỳ thu
     * @param periodYear năm kỳ thu
     * @return {@code true} nếu đã tồn tại hóa đơn của kỳ đó
     */
    boolean existsByApartment_IdAndPeriodMonthAndPeriodYear(
            Long apartmentId, Integer periodMonth, Integer periodYear);

    /**
     * Tìm hóa đơn theo mã hóa đơn duy nhất, nạp sẵn thông tin căn hộ và người xác nhận thu.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT * FROM invoices i JOIN apartments a ON ... LEFT JOIN users u ON ... WHERE i.invoice_code = ?1}.</p>
     *
     * @param invoiceCode mã hóa đơn chuẩn hóa chữ hoa
     * @return hóa đơn nếu tồn tại
     */
    @EntityGraph(attributePaths = {"apartment", "paidBy"})
    Optional<Invoice> findByInvoiceCode(String invoiceCode);

    /**
     * Lấy toàn bộ hóa đơn của một kỳ thu sắp xếp theo mã căn hộ.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT i.* FROM invoices i JOIN apartments a ON a.id = i.apartment_id WHERE i.period_year = ?1 AND i.period_month = ?2 ORDER BY a.room_number ASC}.</p>
     *
     * @param periodYear năm kỳ thu
     * @param periodMonth tháng kỳ thu
     * @return danh sách hóa đơn của kỳ thu
     */
    @EntityGraph(attributePaths = {"apartment", "paidBy"})
    List<Invoice> findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(
            Integer periodYear, Integer periodMonth);

    /**
     * Lọc hóa đơn theo kỳ thu và trạng thái thanh toán (ví dụ danh sách nợ phí).
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT i.* FROM invoices i JOIN apartments a ON a.id = i.apartment_id WHERE i.period_year = ?1 AND i.period_month = ?2 AND i.payment_status = ?3 ORDER BY a.room_number ASC}.</p>
     *
     * @param periodYear năm kỳ thu
     * @param periodMonth tháng kỳ thu
     * @param paymentStatus trạng thái thanh toán cần lọc
     * @return danh sách hóa đơn thỏa điều kiện
     */
    @EntityGraph(attributePaths = {"apartment", "paidBy"})
    List<Invoice> findAllByPeriodYearAndPeriodMonthAndPaymentStatusOrderByApartment_RoomNumberAsc(
            Integer periodYear, Integer periodMonth, PaymentStatus paymentStatus);

    /**
     * Tra cứu lịch sử hóa đơn của một căn hộ mới nhất trước.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT * FROM invoices WHERE apartment_id = ?1 ORDER BY period_year DESC, period_month DESC}.</p>
     *
     * @param apartmentId ID căn hộ
     * @return danh sách hóa đơn của căn hộ
     */
    @EntityGraph(attributePaths = {"apartment", "paidBy"})
    List<Invoice> findAllByApartment_IdOrderByPeriodYearDescPeriodMonthDesc(Long apartmentId);

    /**
     * Tìm hóa đơn theo từ khóa mã phòng và trạng thái thanh toán cho quầy thu ngân.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT i.* FROM invoices i JOIN apartments a ON a.id = i.apartment_id WHERE UPPER(a.room_number) LIKE UPPER(?1) AND i.payment_status = ?2 ORDER BY i.period_year DESC, i.period_month DESC}.</p>
     *
     * @param roomNumberKeyword chuỗi tìm kiếm mã phòng
     * @param paymentStatus trạng thái thanh toán
     * @return danh sách hóa đơn khớp tìm kiếm
     */
    @EntityGraph(attributePaths = {"apartment", "paidBy"})
    List<Invoice> findAllByApartment_RoomNumberContainingIgnoreCaseAndPaymentStatusOrderByPeriodYearDescPeriodMonthDesc(
            String roomNumberKeyword, PaymentStatus paymentStatus);
}
