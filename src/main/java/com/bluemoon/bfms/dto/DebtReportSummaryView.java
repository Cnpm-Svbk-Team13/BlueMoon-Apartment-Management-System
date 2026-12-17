package com.bluemoon.bfms.dto;

import java.math.BigDecimal;

/**
 * Read model tổng hợp tình hình thu và nợ phí bắt buộc của một kỳ tháng/năm (US-011).
 */
public record DebtReportSummaryView(
        int periodMonth,
        int periodYear,
        long totalInvoices,
        long paidCount,
        long unpaidCount,
        BigDecimal totalBilledAmount,
        BigDecimal totalCollectedAmount,
        BigDecimal totalUnpaidAmount,
        BigDecimal collectionRatePercent) {
}
