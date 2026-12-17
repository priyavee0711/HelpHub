package com.helphub.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** A recorded physical-goods contribution. Counts only once the organisation marks it RECEIVED. */
@Entity
@Table(name = "item_donations")
public class ItemDonation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "need_id")
    private Need need;

    @ManyToOne(optional = false)
    @JoinColumn(name = "donor_id")
    private User donor;

    @Column(nullable = false, length = 60)
    private String itemName;

    private int quantity;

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
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public ContributionStatus getStatus() { return status; }
    public void setStatus(ContributionStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isSampleData() { return sampleData; }
    public void setSampleData(boolean sampleData) { this.sampleData = sampleData; }
}
