package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.InvoiceItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Truy vấn chi tiết các khoản thu thuộc hóa đơn trong bảng {@code invoice_items} (US-006, US-007).
 */
public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {
    /**
     * Lấy danh sách khoản phí chi tiết của một hóa đơn kèm biểu phí nguồn.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT * FROM invoice_items WHERE invoice_id = ?1 ORDER BY id ASC}.</p>
     *
     * @param invoiceId ID hóa đơn
     * @return danh sách dòng chi tiết
     */
    @EntityGraph(attributePaths = "feeType")
    List<InvoiceItem> findAllByInvoice_IdOrderByIdAsc(Long invoiceId);

    /**
     * Nạp gộp chi tiết khoản phí cho nhiều hóa đơn để tránh truy vấn N+1 khi dựng bảng kê.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT * FROM invoice_items WHERE invoice_id IN (...) ORDER BY invoice_id ASC, id ASC}.</p>
     *
     * @param invoiceIds tập ID hóa đơn
     * @return danh sách chi tiết đã sắp xếp theo hóa đơn và thứ tự tạo
     */
    @EntityGraph(attributePaths = "feeType")
    List<InvoiceItem> findAllByInvoice_IdInOrderByInvoice_IdAscIdAsc(Collection<Long> invoiceIds);
}
