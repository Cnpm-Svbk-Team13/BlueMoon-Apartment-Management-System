package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.PaymentMethod;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Một dòng dữ liệu đóng góp quỹ tự nguyện trong báo cáo tổng kết hoặc công khai (#P33 / US-010).
 *
 * <p>Khi {@code publicMode = true}, các trường định danh cá nhân ({@code headNationalId},
 * {@code headPhone}) và chi tiết giao dịch nội bộ ({@code paymentMethod}, {@code receiptCode})
 * luôn mang giá trị {@code null} để tuân thủ Nghị định 13/2023/NĐ-CP.</p>
 *
 * @param contributionId ID khoản đóng góp
 * @param fundCode mã đợt vận động
 * @param fundName tên đợt vận động
 * @param roomNumber mã căn hộ
 * @param floorNumber tầng căn hộ
 * @param displayName họ tên hiển thị (ưu tiên chủ hộ hiện tại, fallback người trực tiếp nộp)
 * @param headNationalId số CCCD chủ hộ (luôn {@code null} khi {@code publicMode = true})
 * @param headPhone số điện thoại chủ hộ (luôn {@code null} khi {@code publicMode = true})
 * @param amount số tiền đóng góp (VNĐ, {@code >= 0})
 * @param paymentMethod hình thức nộp ({@code null} khi {@code publicMode = true})
 * @param receiptCode mã phiếu xác nhận ({@code null} khi {@code publicMode = true})
 * @param contributedAt thời gian ghi nhận đóng góp
 */
public record FundContributionRowView(
        Long contributionId,
        String fundCode,
        String fundName,
        String roomNumber,
        int floorNumber,
        String displayName,
        String headNationalId,
        String headPhone,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String receiptCode,
        OffsetDateTime contributedAt) {
}
