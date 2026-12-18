package com.bluemoon.bfms.dto;

import java.util.List;

/**
 * Gói dữ liệu báo cáo đóng góp quỹ tự nguyện (#P33 / US-010).
 *
 * @param summary số liệu tổng hợp và thông tin bộ lọc
 * @param contributions danh sách khoản đóng góp đã áp dụng chế độ ẩn thông tin (nếu bật)
 */
public record FundReportView(
        FundReportSummaryView summary,
        List<FundContributionRowView> contributions) {
}
