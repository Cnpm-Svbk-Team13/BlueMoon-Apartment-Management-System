package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.FundContributionForm;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.CampaignFundStatus;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/** Ghi nhận tiền tự nguyện tại quầy theo P32 / US-009. */
@Service
public class FundContributionService {
    private final PaymentService cashierAccess;
    private final CampaignFundService campaigns;
    private final CampaignFundRepository funds;
    private final ApartmentRepository apartments;
    private final FundContributionRepository contributions;
    private final ReceiptRepository receipts;
    private final AuditLogRepository audits;
    private final Validator validator;

    public FundContributionService(PaymentService cashierAccess, CampaignFundService campaigns,
            CampaignFundRepository funds, ApartmentRepository apartments, FundContributionRepository contributions,
            ReceiptRepository receipts, AuditLogRepository audits, Validator validator) {
        this.cashierAccess = cashierAccess;
        this.campaigns = campaigns;
        this.funds = funds;
        this.apartments = apartments;
        this.contributions = contributions;
        this.receipts = receipts;
        this.audits = audits;
        this.validator = validator;
    }

    /**
     * Lấy danh mục quỹ đang mở và tìm căn theo mã tại quầy.
     *
     * @param query một phần mã căn
     * @param actorId tài khoản quầy
     * @return dữ liệu phục vụ form thu quỹ
     */
    @Transactional(readOnly = true)
    public CashierOptions options(String query, Long actorId) {
        cashierAccess.requireCashier(actorId);
        List<ApartmentOption> matches = query == null || query.isBlank() ? List.of()
                : apartments.findTop20ByRoomNumberContainingIgnoreCaseOrderByRoomNumberAsc(query.strip()).stream()
                        .map(apt -> new ApartmentOption(apt.getId(), apt.getRoomNumber())).toList();
        return new CashierOptions(funds.findAllByStatusOrderByStartDateDescIdDesc(CampaignFundStatus.ACTIVE), matches);
    }

    /**
     * Lưu khoản đóng góp, phiếu xác nhận và audit trong cùng giao dịch.
     *
     * @param form thông tin đóng góp tự nguyện
     * @param actorId tài khoản thu
     * @param ip địa chỉ kết nối để ghi audit
     * @return mã phiếu đã lưu
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ
     * @throws NoSuchElementException nếu quỹ hoặc căn không tồn tại
     * @throws IllegalStateException nếu quỹ đã đóng
     */
    @Transactional(rollbackFor = Exception.class)
    public String record(FundContributionForm form, Long actorId, String ip) {
        var actor = cashierAccess.requireCashier(actorId);
        if (ip != null && ip.length() > 50) {
            throw new IllegalArgumentException("Địa chỉ IP không hợp lệ.");
        }
        CampaignFundService.validateForm(validator, form);
        var fund = campaigns.lockFund(form.fundId());
        if (fund.getStatus() != CampaignFundStatus.ACTIVE) {
            throw new IllegalStateException("Quỹ đã đóng. Vui lòng chọn đợt vận động đang mở.");
        }
        var apartment = apartments.findById(form.apartmentId())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy căn hộ."));
        var contribution = contributions.save(new FundContribution(fund, apartment, form.contributorName(),
                form.amount(), form.paymentMethod(), CampaignFundService.trimOptional(form.notes()), actor));
        String code = "REC-FUND-" + contribution.getId();
        receipts.save(Receipt.forVoluntaryContribution(code, contribution));
        audits.save(new AuditLog(actor, "RECORD_FUND_CONTRIBUTION", "FundContribution",
                contribution.getId(), code, ip));
        return code;
    }

    public record ApartmentOption(Long id, String roomNumber) {
    }

    public record CashierOptions(List<CampaignFund> activeFunds, List<ApartmentOption> apartments) {
    }
}
