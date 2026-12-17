package com.bluemoon.bfms.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Khoản đóng góp độc lập với hóa đơn phí bắt buộc (P30, US-009). */
@Entity
@Table(name = "fund_contributions")
public class FundContribution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fund_id", nullable = false)
    private CampaignFund fund;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;
    @Column(name = "contributor_name", nullable = false, length = 100)
    private String contributorName;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;
    @Column(columnDefinition = "text")
    private String notes;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by_user_id", nullable = false)
    private User recordedBy;
    @Column(name = "contributed_at", insertable = false, updatable = false)
    private OffsetDateTime contributedAt;
    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected FundContribution() {
    }

    public FundContribution(CampaignFund fund, Apartment apartment, String contributorName, BigDecimal amount,
            PaymentMethod paymentMethod, String notes, User recordedBy) {
        this.fund = fund;
        this.apartment = apartment;
        this.contributorName = contributorName;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
        this.recordedBy = recordedBy;
    }

    public Long getId() { return id; }
    public CampaignFund getFund() { return fund; }
    public Apartment getApartment() { return apartment; }
    public String getContributorName() { return contributorName; }
    public BigDecimal getAmount() { return amount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public User getRecordedBy() { return recordedBy; }
    public OffsetDateTime getContributedAt() { return contributedAt; }
}
