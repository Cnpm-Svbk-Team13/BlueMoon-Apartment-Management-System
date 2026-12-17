package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.FeeTypeForm;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

/** Nghiệp vụ cấu hình biểu phí bắt buộc theo m² cho #P20 / US-005. */
@Service
public class FeeTypeService {
    static final BigDecimal SERVICE_MIN = new BigDecimal("2500.00");
    static final BigDecimal SERVICE_MAX = new BigDecimal("16500.00");
    static final BigDecimal MANAGEMENT_MIN = new BigDecimal("7000.00");
    private static final BigDecimal DECIMAL_12_2_MAX = new BigDecimal("9999999999.99");

    private final FeeTypeRepository feeTypeRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public FeeTypeService(
            FeeTypeRepository feeTypeRepository,
            AuditLogRepository auditLogRepository,
            UserRepository userRepository) {
        this.feeTypeRepository = feeTypeRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    /**
     * Lấy toàn bộ biểu phí để hiển thị trên màn hình quản trị.
     *
     * @return danh sách sắp xếp theo nhóm phí và mã phí
     */
    @Transactional(readOnly = true)
    public List<FeeType> listFeeTypes() {
        return feeTypeRepository.findAllByOrderByCategoryAscFeeCodeAsc();
    }

    /**
     * Dựng DTO chỉnh sửa từ biểu phí hiện có.
     *
     * @param id ID biểu phí
     * @return dữ liệu form hiện tại
     * @throws IllegalArgumentException nếu không tìm thấy biểu phí
     */
    @Transactional(readOnly = true)
    public FeeTypeForm getFeeTypeForm(Long id) {
        FeeType feeType = findFeeType(id);
        FeeTypeForm form = new FeeTypeForm();
        form.setFeeCode(feeType.getFeeCode());
        form.setFeeName(feeType.getFeeName());
        form.setCategory(feeType.getCategory());
        form.setUnitPrice(feeType.getUnitPrice());
        form.setActive(feeType.isActive());
        form.setDescription(feeType.getDescription());
        form.setRevision(revisionOf(feeType));
        return form;
    }

    /**
     * Tạo biểu phí và audit trong cùng transaction.
     *
     * @param form dữ liệu biểu phí
     * @param actorId ID tài khoản đang thao tác
     * @param ipAddress IP client tùy chọn
     * @return biểu phí đã lưu
     * @throws IllegalArgumentException nếu dữ liệu hoặc đơn giá vi phạm US-005
     */
    @Transactional(rollbackFor = Exception.class)
    public FeeType createFeeType(FeeTypeForm form, Long actorId, String ipAddress) {
        requireActorId(actorId);
        ValidatedFee input = validate(form);
        if (feeTypeRepository.existsByFeeCode(input.feeCode())) {
            throw new IllegalArgumentException("Mã biểu phí đã tồn tại.");
        }

        FeeType feeType = new FeeType(
                input.feeCode(), input.feeName(), input.category(), input.unitPrice(), input.description());
        feeType.setActive(input.active());
        FeeType saved = feeTypeRepository.saveAndFlush(feeType);
        audit("CREATE", saved, actorId, ipAddress);
        return saved;
    }

    /**
     * Cập nhật biểu phí và audit trong cùng transaction.
     *
     * @param id ID biểu phí
     * @param form dữ liệu cập nhật kèm revision từ lúc mở form
     * @param actorId ID tài khoản đang thao tác
     * @param ipAddress IP client tùy chọn
     * @return biểu phí đã cập nhật
     * @throws IllegalArgumentException nếu biểu phí không tồn tại, form đã cũ hoặc dữ liệu không hợp lệ
     */
    @Transactional(rollbackFor = Exception.class)
    public FeeType updateFeeType(Long id, FeeTypeForm form, Long actorId, String ipAddress) {
        requireActorId(actorId);
        ValidatedFee input = validate(form);
        FeeType feeType = findFeeTypeForUpdate(id);
        if (!revisionOf(feeType).equals(form.getRevision())) {
            throw new IllegalArgumentException("Biểu phí đã thay đổi hoặc form thiếu phiên bản. Hãy mở lại form.");
        }
        if (!feeType.getFeeCode().equals(input.feeCode())) {
            throw new IllegalArgumentException("Không được thay đổi mã biểu phí sau khi tạo.");
        }
        feeType.updateDetails(
                input.feeName(), input.category(), input.unitPrice(), input.active(), input.description());
        FeeType saved = feeTypeRepository.saveAndFlush(feeType);
        audit("UPDATE", saved, actorId, ipAddress);
        return saved;
    }

    /**
     * Bật hoặc tắt biểu phí cho các kỳ lập bảng kê tiếp theo.
     *
     * @param id ID biểu phí
     * @param active trạng thái mới
     * @param actorId ID tài khoản đang thao tác
     * @param ipAddress IP client tùy chọn
     * @return biểu phí đã cập nhật
     * @throws IllegalArgumentException nếu ID tài khoản không hợp lệ hoặc không tìm thấy biểu phí
     */
    @Transactional(rollbackFor = Exception.class)
    public FeeType setActive(Long id, boolean active, Long actorId, String ipAddress) {
        requireActorId(actorId);
        FeeType feeType = findFeeTypeForUpdate(id);
        feeType.setActive(active);
        FeeType saved = feeTypeRepository.saveAndFlush(feeType);
        audit(active ? "ACTIVATE" : "DEACTIVATE", saved, actorId, ipAddress);
        return saved;
    }

    private FeeType findFeeType(Long id) {
        return feeTypeRepository.findById(requireFeeId(id))
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy biểu phí."));
    }

    private FeeType findFeeTypeForUpdate(Long id) {
        return feeTypeRepository.findByIdForUpdate(requireFeeId(id))
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy biểu phí."));
    }

    private Long requireFeeId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID biểu phí không hợp lệ.");
        }
        return id;
    }

    private String revisionOf(FeeType feeType) {
        // Độ dài của tên phân tách trường này với mô tả, kể cả khi có dấu phân cách trong nội dung.
        String name = feeType.getFeeName();
        String description = feeType.getDescription();
        String snapshot = feeType.getId() + "|" + feeType.getCategory() + "|"
                + feeType.getUnitPrice().stripTrailingZeros().toPlainString() + "|" + feeType.isActive()
                + "|" + name.length() + ":" + name + (description == null ? "0" : "1" + description);
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(snapshot.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 không khả dụng.", exception);
        }
    }

    private ValidatedFee validate(FeeTypeForm form) {
        if (form == null) {
            throw new IllegalArgumentException("Thiếu thông tin biểu phí.");
        }
        String feeCode = normalizeRequired(form.getFeeCode(), 30, "Mã biểu phí").toUpperCase(Locale.ROOT);
        String feeName = normalizeRequired(form.getFeeName(), 150, "Tên biểu phí");
        FeeCategory category = form.getCategory();
        BigDecimal unitPrice = form.getUnitPrice();
        if (category == null) {
            throw new IllegalArgumentException("Loại biểu phí không được để trống.");
        }
        validatePrice(category, unitPrice);
        String description = normalizeOptional(form.getDescription(), 1000, "Mô tả");
        return new ValidatedFee(
                feeCode, feeName, category, unitPrice, Boolean.TRUE.equals(form.getActive()), description);
    }

    private void validatePrice(FeeCategory category, BigDecimal unitPrice) {
        if (unitPrice == null) {
            throw new IllegalArgumentException("Đơn giá không được để trống.");
        }
        if (unitPrice.scale() > 2 || unitPrice.compareTo(DECIMAL_12_2_MAX) > 0) {
            throw new IllegalArgumentException("Đơn giá phải vừa DECIMAL(12,2) và có tối đa 2 chữ số thập phân.");
        }
        if (category == FeeCategory.SERVICE_MANDATORY
                && (unitPrice.compareTo(SERVICE_MIN) < 0 || unitPrice.compareTo(SERVICE_MAX) > 0)) {
            throw new IllegalArgumentException("Phí dịch vụ phải từ 2.500 đến 16.500 VNĐ/m²/tháng.");
        }
        if (category == FeeCategory.MANAGEMENT_MANDATORY
                && unitPrice.compareTo(MANAGEMENT_MIN) < 0) {
            throw new IllegalArgumentException("Phí quản lý phải từ 7.000 VNĐ/m²/tháng.");
        }
    }

    private String normalizeRequired(String value, int maxLength, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " không được để trống.");
        }
        String normalized = value.trim();
        if (normalized.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " vượt quá " + maxLength + " ký tự.");
        }
        return normalized;
    }

    private String normalizeOptional(String value, int maxLength, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " vượt quá " + maxLength + " ký tự.");
        }
        return normalized;
    }

    private void requireActorId(Long actorId) {
        if (actorId == null || actorId <= 0) {
            throw new IllegalArgumentException("Thiếu tài khoản thực hiện.");
        }
    }

    private void audit(String action, FeeType feeType, Long actorId, String ipAddress) {
        AuditLog auditLog = new AuditLog(
                userRepository.getReferenceById(actorId),
                action,
                "FeeType",
                feeType.getId(),
                action + " fee type " + feeType.getFeeCode(),
                ipAddress);
        auditLogRepository.saveAndFlush(auditLog);
    }

    private record ValidatedFee(
            String feeCode,
            String feeName,
            FeeCategory category,
            BigDecimal unitPrice,
            boolean active,
            String description) {
    }
}
