package com.bluemoon.bfms.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Thống kê tổng hợp báo cáo đóng góp quỹ tự nguyện (#P33 / US-010).
 *
 * @param fundId ID đợt vận động đã lọc (hoặc {@code null} nếu xem tất cả)
 * @param fundCode mã đợt vận động đã lọc (hoặc {@code null})
 * @param fundName tên đợt vận động đã lọc (hoặc {@code null})
 * @param fromDate ngày bắt đầu lọc (bao gồm), có thể {@code null}
 * @param toDate ngày kết thúc lọc (bao gồm), có thể {@code null}
 * @param minFloor tầng bắt đầu lọc (1..30), có thể {@code null}
 * @param maxFloor tầng kết thúc lọc (1..30), có thể {@code null}
 * @param publicMode {@code true} khi bật chế độ công khai sảnh (ẩn CCCD và SĐT theo NĐ 13/2023)
 * @param totalCollectedAmount tổng số tiền đã thu (VNĐ, scale 2)
 * @param contributionCount tổng số lượt đóng góp khớp bộ lọc
 * @param participatingApartmentCount số căn hộ duy nhất có đóng góp {@code > 0}
 * @param totalBuildingApartments tổng số căn hộ toàn tòa nhà
 * @param participationRatePercent tỷ lệ tham gia toàn tòa nhà (%, scale 2)
 */
public record FundReportSummaryView(
        Long fundId,
        String fundCode,
        String fundName,
        LocalDate fromDate,
        LocalDate toDate,
        Integer minFloor,
        Integer maxFloor,
        boolean publicMode,
        BigDecimal totalCollectedAmount,
        long contributionCount,
        long participatingApartmentCount,
        long totalBuildingApartments,
        BigDecimal participationRatePercent) {
}
