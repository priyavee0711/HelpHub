package com.helphub.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** A recorded money contribution. NOT a verified payment: the organisation confirms receipt. */
@Entity
@Table(name = "money_donations")
public class MoneyDonation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "need_id")
    private Need need;

    @ManyToOne(optional = false)
    @JoinColumn(name = "donor_id")
    private User donor;

    /** Amount in rupees. */
    private long amount;

    @Column(length = 200)
    private String note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContributionStatus status = ContributionStatus.PLEDGED;

    private LocalDateTime createdAt = LocalDateTime.now();
    private boolean sampleData;

    public Long getId() { return id; }
    public Need getNeed() { return need; }
    public void setNeed(Need need) { this.need = need; }
    public User getDonor() { return donor; }
    public void setDonor(User donor) { this.donor = donor; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public ContributionStatus getStatus() { return status; }
    public void setStatus(ContributionStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isSampleData() { return sampleData; }
    public void setSampleData(boolean sampleData) { this.sampleData = sampleData; }
}
