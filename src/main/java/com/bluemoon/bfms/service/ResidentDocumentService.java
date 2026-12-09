package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.ResidentDocumentView;
import com.bluemoon.bfms.exception.ResidentNotFoundException;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.DocumentType;
import com.bluemoon.bfms.model.Resident;
import com.bluemoon.bfms.model.ResidentDocument;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.ResidentDocumentRepository;
import com.bluemoon.bfms.repository.ResidentRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Quản lý tải lên, xem trước và tải xuống tệp đính kèm hồ sơ nhân khẩu (US-002 AC 4).
 *
 * <p>Kiểm tra dung lượng {@code <= 5 MB}, whitelist định dạng ảnh/PDF kết hợp chữ ký
 * nhị phân (magic bytes), đặt tên tệp lưu trữ bằng UUID để tránh path traversal và
 * giữ metadata chỉ thêm mới trong bảng {@code resident_documents}.</p>
 */
@Service
public class ResidentDocumentService {
    public static final long MAX_FILE_SIZE_BYTES = ResidentDocument.MAX_FILE_SIZE_BYTES;

    private static final Map<String, String> ALLOWED_MIME_EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "application/pdf", ".pdf");

    private final ResidentRepository residents;
    private final ResidentDocumentRepository documents;
    private final UserRepository users;
    private final AuditLogRepository audits;
    private final Path storageRoot;

    /**
     * Constructor Spring đọc đường dẫn thư mục lưu tệp từ cấu hình
     * {@code bluemoon.storage.resident-documents-dir} (mặc định {@code ./uploads/resident-documents}).
     */
    @Autowired
    public ResidentDocumentService(
            ResidentRepository residents,
            ResidentDocumentRepository documents,
            UserRepository users,
            AuditLogRepository audits,
            @Value("${bluemoon.storage.resident-documents-dir:./uploads/resident-documents}") String storageDir) {
        this(residents, documents, users, audits, Path.of(storageDir));
    }

    /** Constructor package-private cho phép truyền {@code @TempDir} trong unit test. */
    ResidentDocumentService(
            ResidentRepository residents,
            ResidentDocumentRepository documents,
            UserRepository users,
            AuditLogRepository audits,
            Path storageRoot) {
        this.residents = residents;
        this.documents = documents;
        this.users = users;
        this.audits = audits;
        this.storageRoot = storageRoot.toAbsolutePath().normalize();
    }

    /**
     * Tải tệp đính kèm hợp lệ ({@code <= 5 MB}, JPEG/PNG/WEBP/PDF) cho nhân khẩu.
     *
     * @param residentId ID nhân khẩu sở hữu giấy tờ
     * @param documentType loại giấy tờ đính kèm
     * @param file tệp tải lên từ form multipart
     * @param actorId ID tài khoản thực hiện tải lên
     * @param ipAddress địa chỉ IP client tùy chọn
     * @return metadata tệp đã lưu
     * @throws ResidentNotFoundException nếu không tìm thấy nhân khẩu
     * @throws IllegalArgumentException nếu tệp rỗng, vượt quá 5 MB, sai định dạng hoặc giả mạo nội dung
     */
    @Transactional(rollbackFor = Exception.class)
    public ResidentDocumentView uploadDocument(
            Long residentId,
            DocumentType documentType,
            MultipartFile file,
            Long actorId,
            String ipAddress) {
        if (residentId == null || residentId <= 0) {
            throw new ResidentNotFoundException();
        }
        if (documentType == null) {
            throw new IllegalArgumentException("Vui lòng chọn loại giấy tờ đính kèm.");
        }
        if (actorId == null || actorId <= 0 || (ipAddress != null && ipAddress.length() > 50)) {
            throw new IllegalArgumentException("Thông tin người thao tác hoặc IP không hợp lệ.");
        }
        if (file == null || file.isEmpty() || file.getSize() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn tệp đính kèm không rỗng.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("Dung lượng tệp vượt quá giới hạn tối đa 5 MB.");
        }

        String contentType = normalizeContentType(file.getContentType());
        String extension = ALLOWED_MIME_EXTENSIONS.get(contentType);
        if (extension == null) {
            throw new IllegalArgumentException("Chỉ chấp nhận tệp ảnh (JPG, PNG, WEBP) hoặc PDF.");
        }

        byte[] content = readBytes(file);
        if (!matchesSignature(contentType, content)) {
            throw new IllegalArgumentException("Nội dung tệp không khớp với định dạng ảnh/PDF cho phép.");
        }

        Resident resident = residents.findByIdWithDetails(residentId)
                .orElseThrow(ResidentNotFoundException::new);
        User actor = users.findById(actorId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản người thao tác."));

        String originalFilename = sanitizeOriginalFilename(file.getOriginalFilename(), extension);
        String storedFilename = UUID.randomUUID() + extension;
        Path target = resolveSafePath(storedFilename);

        writeBytesToDisk(target, content);
        try {
            ResidentDocument saved = documents.save(new ResidentDocument(
                    resident,
                    documentType,
                    originalFilename,
                    storedFilename,
                    contentType,
                    content.length,
                    actor));
            audits.save(new AuditLog(
                    actor,
                    "UPLOAD_RESIDENT_DOCUMENT",
                    "ResidentDocument",
                    saved.getId(),
                    "Đính kèm " + documentType + " (" + originalFilename + ") cho nhân khẩu ID=" + residentId,
                    ipAddress));
            return toView(saved, actor.getUsername());
        } catch (RuntimeException exception) {
            // Tránh để lại tệp rác trên ổ đĩa nếu transaction DB thất bại.
            deleteQuietly(target);
            throw exception;
        }
    }

    /**
     * Lấy danh sách giấy tờ đính kèm của một nhân khẩu.
     *
     * @param residentId ID nhân khẩu
     * @return danh sách metadata tài liệu mới nhất trước
     * @throws ResidentNotFoundException nếu không tìm thấy nhân khẩu
     */
    @Transactional(readOnly = true)
    public List<ResidentDocumentView> getDocuments(Long residentId) {
        if (residentId == null || residentId <= 0 || !residents.existsById(residentId)) {
            throw new ResidentNotFoundException();
        }
        return documents.findAllByResidentIdOrderByUploadedAtDescIdDesc(residentId).stream()
                .map(doc -> toView(doc, doc.getUploadedBy().getUsername()))
                .toList();
    }

    /**
     * Nạp tệp vật lý an toàn phục vụ xem trước (preview) hoặc tải về (download).
     *
     * @param residentId ID nhân khẩu sở hữu tài liệu
     * @param documentId ID tài liệu cần tải
     * @return tài nguyên tệp kèm MIME type và tên gốc để Controller trả response
     * @throws IllegalArgumentException nếu tài liệu không tồn tại, không thuộc nhân khẩu hoặc tệp đĩa không khả dụng
     */
    @Transactional(readOnly = true)
    public LoadedDocument loadDocument(Long residentId, Long documentId) {
        if (residentId == null || residentId <= 0 || documentId == null || documentId <= 0) {
            throw new IllegalArgumentException("Không tìm thấy tệp đính kèm yêu cầu.");
        }
        ResidentDocument document = documents.findByIdAndResidentId(documentId, residentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tệp đính kèm yêu cầu."));
        Path target = resolveSafePath(document.getStoredFilename());
        if (!Files.isRegularFile(target) || !Files.isReadable(target)) {
            throw new IllegalArgumentException("Tệp đính kèm không còn tồn tại trên máy chủ.");
        }
        return new LoadedDocument(
                new PathResource(target),
                document.getOriginalFilename(),
                document.getContentType(),
                document.getFileSizeBytes());
    }

    private ResidentDocumentView toView(ResidentDocument document, String username) {
        return new ResidentDocumentView(
                document.getId(),
                document.getResident().getId(),
                document.getDocumentType(),
                document.getOriginalFilename(),
                document.getContentType(),
                document.getFileSizeBytes(),
                username,
                document.getUploadedAt());
    }

    private Path resolveSafePath(String storedFilename) {
        if (storedFilename == null || storedFilename.isBlank()
                || storedFilename.contains("/") || storedFilename.contains("\\")
                || storedFilename.contains("..")) {
            throw new IllegalArgumentException("Tên tệp lưu trữ không hợp lệ.");
        }
        Path target = storageRoot.resolve(storedFilename).normalize();
        if (!target.startsWith(storageRoot)) {
            throw new IllegalArgumentException("Đường dẫn tệp lưu trữ không hợp lệ.");
        }
        return target;
    }

    private void writeBytesToDisk(Path target, byte[] content) {
        try {
            Files.createDirectories(storageRoot);
            Files.write(target, content);
        } catch (IOException exception) {
            throw new IllegalStateException("Không thể lưu tệp đính kèm xuống ổ đĩa.", exception);
        }
    }

    private static byte[] readBytes(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            if (bytes.length == 0 || bytes.length > MAX_FILE_SIZE_BYTES) {
                throw new IllegalArgumentException("Dung lượng tệp phải trong khoảng 1 byte đến 5 MB.");
            }
            return bytes;
        } catch (IOException exception) {
            throw new IllegalArgumentException("Không thể đọc nội dung tệp tải lên.", exception);
        }
    }

    private static void deleteQuietly(Path target) {
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // Không che lấp lỗi nghiệp vụ/DB gốc.
        }
    }

    private static String normalizeContentType(String contentType) {
        if (contentType == null) {
            return "";
        }
        String normalized = contentType.strip().toLowerCase(Locale.ROOT);
        int semicolon = normalized.indexOf(';');
        if (semicolon >= 0) {
            normalized = normalized.substring(0, semicolon).strip();
        }
        if ("image/jpg".equals(normalized)) {
            return "image/jpeg";
        }
        return normalized;
    }

    private static String sanitizeOriginalFilename(String rawFilename, String fallbackExtension) {
        if (rawFilename == null || rawFilename.isBlank()) {
            return "document" + fallbackExtension;
        }
        String baseName = rawFilename.replace('\\', '/');
        int lastSlash = baseName.lastIndexOf('/');
        if (lastSlash >= 0) {
            baseName = baseName.substring(lastSlash + 1);
        }
        baseName = baseName.strip().replaceAll("[\\p{Cntrl}]", "");
        if (baseName.isBlank() || ".".equals(baseName) || "..".equals(baseName)) {
            return "document" + fallbackExtension;
        }
        return baseName.length() > 255 ? baseName.substring(0, 255) : baseName;
    }

    private static boolean matchesSignature(String contentType, byte[] bytes) {
        return switch (contentType) {
            case "image/jpeg" -> bytes.length >= 3
                    && (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
            case "image/png" -> bytes.length >= 8
                    && (bytes[0] & 0xFF) == 0x89
                    && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G'
                    && bytes[4] == 0x0D && bytes[5] == 0x0A
                    && bytes[6] == 0x1A && bytes[7] == 0x0A;
            case "image/webp" -> bytes.length >= 12
                    && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                    && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
            case "application/pdf" -> bytes.length >= 5
                    && bytes[0] == '%' && bytes[1] == 'P' && bytes[2] == 'D'
                    && bytes[3] == 'F' && bytes[4] == '-';
            default -> false;
        };
    }

    /**
     * Thông tin tệp đã nạp từ đĩa để Controller trả về trình duyệt (preview hoặc tải xuống).
     */
    public record LoadedDocument(
            Resource resource,
            String originalFilename,
            String contentType,
            long fileSizeBytes) {
    }
}
