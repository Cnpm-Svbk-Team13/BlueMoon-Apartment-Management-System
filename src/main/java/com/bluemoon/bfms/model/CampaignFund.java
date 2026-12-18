package com.bluemoon.bfms.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/** Đợt vận động tự nguyện (P30, US-008). */
@Entity
@Table(name = "campaign_funds")
public class CampaignFund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fund_code", nullable = false, unique = true, length = 30)
    private String fundCode;
    @Column(name = "fund_name", nullable = false, length = 150)
    private String fundName;
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    @Column(columnDefinition = "text")
    private String purpose;
    @Column(name = "recipient_organization", length = 200)
    private String recipientOrganization;
    @Column(name = "target_amount", precision = 12, scale = 2)
    private BigDecimal targetAmount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CampaignFundStatus status = CampaignFundStatus.ACTIVE;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdBy;
    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    protected CampaignFund() {
    }

    public CampaignFund(String fundCode, String fundName, LocalDate startDate, LocalDate endDate,
            String purpose, String recipientOrganization, BigDecimal targetAmount, User createdBy) {
        this.fundCode = fundCode;
        this.createdBy = createdBy;
        updateDetails(fundName, startDate, endDate, purpose, recipientOrganization, targetAmount);
    }

    public void updateDetails(String fundName, LocalDate startDate, LocalDate endDate,
            String purpose, String recipientOrganization, BigDecimal targetAmount) {
        this.fundName = fundName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.purpose = purpose;
        this.recipientOrganization = recipientOrganization;
        this.targetAmount = targetAmount;
    }

    public void setStatus(CampaignFundStatus status) {
        this.status = java.util.Objects.requireNonNull(status);
    }

    public Long getId() { return id; }
    public String getFundCode() { return fundCode; }
    public String getFundName() { return fundName; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getPurpose() { return purpose; }
    public String getRecipientOrganization() { return recipientOrganization; }
    public BigDecimal getTargetAmount() { return targetAmount; }
    public CampaignFundStatus getStatus() { return status; }
}
