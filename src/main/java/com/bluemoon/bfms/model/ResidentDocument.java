package com.bluemoon.bfms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

/**
 * Ánh xạ metadata tệp đính kèm của nhân khẩu trong bảng {@code resident_documents} (US-002 AC 4).
 *
 * <p>Tệp nhị phân được lưu ngoài cơ sở dữ liệu theo {@code storedFilename} (UUID)
 * để tránh phình DB và ngăn lỗ hổng path traversal.</p>
 */
@Entity
@Table(name = "resident_documents")
public class ResidentDocument {
    public static final long MAX_FILE_SIZE_BYTES = 5_242_880L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Tệp đính kèm phải gắn với một nhân khẩu.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resident_id", nullable = false)
    private Resident resident;

    @NotNull(message = "Loại giấy tờ không được để trống.")
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 30)
    private DocumentType documentType;

    @NotBlank(message = "Tên tệp gốc không được để trống.")
    @Size(max = 255)
    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @NotBlank(message = "Tên tệp lưu trữ không được để trống.")
    @Size(max = 255)
    @Column(name = "stored_filename", nullable = false, unique = true, length = 255)
    private String storedFilename;

    @NotBlank(message = "Định dạng MIME không được để trống.")
    @Size(max = 100)
    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Min(1)
    @Max(MAX_FILE_SIZE_BYTES)
    @Column(name = "file_size_bytes", nullable = false)
    private long fileSizeBytes;

    @NotNull(message = "Người tải lên không được để trống.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by_user_id", nullable = false)
    private User uploadedBy;

    @Column(name = "uploaded_at", insertable = false, updatable = false)
    private OffsetDateTime uploadedAt;

    protected ResidentDocument() {
    }

    /**
     * Khởi tạo metadata tệp đính kèm hợp lệ cho hồ sơ nhân khẩu.
     *
     * @param resident nhân khẩu sở hữu giấy tờ
     * @param documentType loại giấy tờ
     * @param originalFilename tên tệp gốc đã chuẩn hóa
     * @param storedFilename tên tệp UUID lưu trên đĩa
     * @param contentType MIME type hợp lệ
     * @param fileSizeBytes dung lượng tệp theo byte (1..5242880)
     * @param uploadedBy tài khoản thực hiện tải lên
     */
    public ResidentDocument(Resident resident, DocumentType documentType, String originalFilename,
            String storedFilename, String contentType, long fileSizeBytes, User uploadedBy) {
        this.resident = resident;
        this.documentType = documentType;
        this.originalFilename = originalFilename;
        this.storedFilename = storedFilename;
        this.contentType = contentType;
        this.fileSizeBytes = fileSizeBytes;
        this.uploadedBy = uploadedBy;
    }

    /** @return khóa chính bản ghi tài liệu */
    public Long getId() {
        return id;
    }

    /** @return nhân khẩu sở hữu tài liệu */
    public Resident getResident() {
        return resident;
    }

    /** @return loại giấy tờ đính kèm */
    public DocumentType getDocumentType() {
        return documentType;
    }

    /** @return tên tệp gốc khi tải lên */
    public String getOriginalFilename() {
        return originalFilename;
    }

    /** @return tên tệp ngẫu nhiên lưu trên ổ đĩa */
    public String getStoredFilename() {
        return storedFilename;
    }

    /** @return MIME type của tệp */
    public String getContentType() {
        return contentType;
    }

    /** @return dung lượng tệp tính bằng byte */
    public long getFileSizeBytes() {
        return fileSizeBytes;
    }

    /** @return tài khoản đã tải lên */
    public User getUploadedBy() {
        return uploadedBy;
    }

    /** @return thời điểm tải lên do database ghi nhận */
    public OffsetDateTime getUploadedAt() {
        return uploadedAt;
    }
}
