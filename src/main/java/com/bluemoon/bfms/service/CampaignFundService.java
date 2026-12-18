package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.CampaignFundForm;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.CampaignFundStatus;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.UserRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;

/** Nghiệp vụ quản lý đợt vận động theo P31 / US-008. */
@Service
public class CampaignFundService {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");

    private final CampaignFundRepository funds;
    private final ApartmentAccessService access;
    private final UserRepository users;
    private final AuditLogRepository audits;
    private final Validator validator;

    public CampaignFundService(CampaignFundRepository funds, ApartmentAccessService access,
            UserRepository users, AuditLogRepository audits, Validator validator) {
        this.funds = funds;
        this.access = access;
        this.users = users;
        this.audits = audits;
        this.validator = validator;
    }

    /**
     * Liệt kê đợt vận động, đánh dấu quỹ còn mở sau ngày kết thúc tại Việt Nam.
     *
     * @param actorId tài khoản quản lý
     * @return danh sách quản lý kèm cờ nhắc đóng quỹ
     */
    @Transactional(readOnly = true)
    public List<CampaignRow> list(Long actorId) {
        access.requireEditorId(actorId);
        LocalDate today = LocalDate.now(VIETNAM);
        return funds.findAllByOrderByStartDateDescIdDesc().stream()
                .map(fund -> new CampaignRow(fund,
                        fund.getStatus() == CampaignFundStatus.ACTIVE && fund.getEndDate().isBefore(today)))
                .toList();
    }

    /**
     * Đọc dữ liệu hiện có để dựng form chỉnh sửa.
     *
     * @param id ID quỹ
     * @param actorId tài khoản quản lý
     * @return dữ liệu của đợt vận động
     * @throws NoSuchElementException nếu quỹ không tồn tại
     */
    @Transactional(readOnly = true)
    public CampaignFund find(Long id, Long actorId) {
        access.requireEditorId(actorId);
        return funds.findById(id).orElseThrow(() -> new NoSuchElementException("Không tìm thấy đợt vận động."));
    }

    /**
     * Tạo quỹ đang mở và ghi audit trong cùng giao dịch.
     *
     * @param form dữ liệu đợt vận động
     * @param actorId tài khoản quản lý
     * @param ip địa chỉ kết nối để ghi audit
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ
     */
    @Transactional(rollbackFor = Exception.class)
    public void create(CampaignFundForm form, Long actorId, String ip) {
        User actor = manager(actorId);
        validateCampaign(form);
        String code = "FUND-" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 24).toUpperCase(Locale.ROOT);
        var saved = funds.save(new CampaignFund(code, form.fundName().strip(),
                form.startDate(), form.endDate(), trimOptional(form.purpose()),
                trimOptional(form.recipientOrganization()), form.targetAmount(), actor));
        audit(actor, "CREATE_FUND", saved, ip);
    }

    /**
     * Sửa nội dung đợt vận động và ghi audit.
     *
     * @param id ID quỹ
     * @param form dữ liệu điều chỉnh
     * @param actorId tài khoản quản lý
     * @param ip địa chỉ kết nối để ghi audit
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CampaignFundForm form, Long actorId, String ip) {
        User actor = manager(actorId);
        validateCampaign(form);
        var fund = lockFund(id);
        fund.updateDetails(form.fundName().strip(), form.startDate(), form.endDate(),
                trimOptional(form.purpose()), trimOptional(form.recipientOrganization()), form.targetAmount());
        audit(actor, "UPDATE_FUND", fund, ip);
    }

    /**
     * Đóng hoặc mở quỹ thủ công. Lệnh lặp cùng trạng thái không sinh thêm audit.
     *
     * @param id ID quỹ
     * @param status trạng thái muốn đặt
     * @param actorId tài khoản quản lý
     * @param ip địa chỉ kết nối để ghi audit
     */
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, CampaignFundStatus status, Long actorId, String ip) {
        User actor = manager(actorId);
        if (status == null) {
            throw new IllegalArgumentException("Vui lòng chọn trạng thái quỹ.");
        }
        var fund = lockFund(id);
        if (fund.getStatus() != status) {
            fund.setStatus(status);
            audit(actor, status == CampaignFundStatus.CLOSED ? "CLOSE_FUND" : "REOPEN_FUND", fund, ip);
        }
    }

    CampaignFund lockFund(Long id) {
        return funds.findByIdForUpdate(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy đợt vận động."));
    }

    private User manager(Long actorId) {
        return users.getReferenceById(access.requireEditorId(actorId));
    }

    private void validateCampaign(CampaignFundForm form) {
        validateForm(validator, form);
        if (form.endDate().isBefore(form.startDate())) {
            throw new IllegalArgumentException("Ngày kết thúc không được trước ngày bắt đầu.");
        }
    }

    static void validateForm(Validator validator, Object form) {
        if (form == null) {
            throw new IllegalArgumentException("Vui lòng nhập thông tin.");
        }
        validator.validate(form).stream()
                .min(Comparator.comparing(violation -> violation.getPropertyPath().toString()))
                .map(ConstraintViolation::getMessage)
                .ifPresent(message -> { throw new IllegalArgumentException(message); });
    }

    static String trimOptional(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private void audit(User actor, String action, CampaignFund fund, String ip) {
        audits.save(new AuditLog(actor, action, "CampaignFund", fund.getId(), fund.getFundCode(), ip));
    }

    public record CampaignRow(CampaignFund fund, boolean overdue) {
    }
}
