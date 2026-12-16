package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Read model tổng hợp hóa đơn phục vụ bảng kê công nợ và quầy thu ngân (US-006, US-007, US-011).
 *
 * @param invoiceId ID hóa đơn
 * @param invoiceCode mã hóa đơn
 * @param apartmentId ID căn hộ
 * @param roomNumber mã căn hộ
 * @param floorNumber tầng của căn hộ
 * @param periodMonth tháng kỳ thu
 * @param periodYear năm kỳ thu
 * @param areaSqmSnapshot diện tích thông thủy snapshot tại thời điểm lập bảng kê
 * @param totalAmount tổng tiền phải thu
 * @param paymentStatus trạng thái thanh toán
 * @param dueDate hạn nộp
 * @param paidAt thời điểm đã thu (null nếu chưa nộp)
 * @param paidByUsername username thu ngân xác nhận (null nếu chưa nộp)
 * @param version phiên bản khóa lạc quan hiện tại
 * @param receiptCode mã biên lai đã lưu khi có trong kết quả tra cứu
 * @param items danh sách các dòng khoản thu chi tiết
 */
public record InvoiceSummaryView(
        Long invoiceId,
        String invoiceCode,
        Long apartmentId,
        String roomNumber,
        Integer floorNumber,
        Integer periodMonth,
        Integer periodYear,
        BigDecimal areaSqmSnapshot,
        BigDecimal totalAmount,
        PaymentStatus paymentStatus,
        LocalDate dueDate,
        OffsetDateTime paidAt,
        String paidByUsername,
        Long version,
        String receiptCode,
        List<InvoiceItemView> items) {
}
