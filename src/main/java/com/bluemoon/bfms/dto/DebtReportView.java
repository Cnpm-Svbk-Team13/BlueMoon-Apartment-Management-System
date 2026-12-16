package com.bluemoon.bfms.dto;

import java.util.List;

/**
 * Gói dữ liệu báo cáo công nợ kỳ thu và lịch sử thanh toán theo căn hộ (US-011).
 */
public record DebtReportView(
        DebtReportSummaryView summary,
        List<DebtInvoiceRowView> unpaidInvoices,
        List<ApartmentPaymentHistoryRowView> paymentHistory,
        String roomNumber) {
}
