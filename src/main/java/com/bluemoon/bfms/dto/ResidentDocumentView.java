package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.DocumentType;

import java.time.OffsetDateTime;

/**
 * Read model bất biến mô tả tệp đính kèm hồ sơ nhân khẩu (US-002 AC 4).
 */
public record ResidentDocumentView(
        Long id,
        Long residentId,
        DocumentType documentType,
        String originalFilename,
        String contentType,
        long fileSizeBytes,
        String uploadedByUsername,
        OffsetDateTime uploadedAt) {
}
