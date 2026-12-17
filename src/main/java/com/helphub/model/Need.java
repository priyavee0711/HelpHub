package com.helphub.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A community requirement published by an organisation.
 * A target of 0 means "this kind of help is not requested".
 */
@Entity
@Table(name = "needs")
public class Need {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "organisation_id")
    private User organisation;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(length = 100)
    private String location;

    private LocalDate deadline;

    /** Money target in rupees (0 = not requested). */
    private long targetAmount;

    /** What kind of item is needed, e.g. "Blankets". */
    @Column(length = 60)
    private String itemName;

    /** Number of items needed (0 = not requested). */
    private int targetQuantity;

    /** Number of volunteers needed (0 = not requested). */
    private int volunteersNeeded;

    private LocalDateTime createdAt = LocalDateTime.now();

    /** true for demo needs created by SampleDataLoader. */
    private boolean sampleData;

    public boolean needsMoney() { return targetAmount > 0; }
    public boolean needsItems() { return targetQuantity > 0; }
    public boolean needsVolunteers() { return volunteersNeeded > 0; }
    public boolean isPastDeadline() { return deadline != null && deadline.isBefore(LocalDate.now()); }

    public Long getId() { return id; }
    public User getOrganisation() { return organisation; }
    public void setOrganisation(User organisation) { this.organisation = organisation; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public long getTargetAmount() { return targetAmount; }
    public void setTargetAmount(long targetAmount) { this.targetAmount = targetAmount; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public int getTargetQuantity() { return targetQuantity; }
    public void setTargetQuantity(int targetQuantity) { this.targetQuantity = targetQuantity; }
    public int getVolunteersNeeded() { return volunteersNeeded; }
    public void setVolunteersNeeded(int volunteersNeeded) { this.volunteersNeeded = volunteersNeeded; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isSampleData() { return sampleData; }
    public void setSampleData(boolean sampleData) { this.sampleData = sampleData; }
}
