package com.helphub.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** A volunteer signing up for a need. One registration per volunteer per need. */
@Entity
@Table(name = "volunteer_registrations",
       uniqueConstraints = @UniqueConstraint(columnNames = {"need_id", "volunteer_id"}))
public class VolunteerRegistration {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "need_id")
    private Need need;

    @ManyToOne(optional = false)
    @JoinColumn(name = "volunteer_id")
    private User volunteer;

    @Column(length = 200)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VolunteerStatus status = VolunteerStatus.REGISTERED;

    private LocalDateTime createdAt = LocalDateTime.now();
    private boolean sampleData;

    public Long getId() { return id; }
    public Need getNeed() { return need; }
    public void setNeed(Need need) { this.need = need; }
    public User getVolunteer() { return volunteer; }
    public void setVolunteer(User volunteer) { this.volunteer = volunteer; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public VolunteerStatus getStatus() { return status; }
    public void setStatus(VolunteerStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isSampleData() { return sampleData; }
    public void setSampleData(boolean sampleData) { this.sampleData = sampleData; }
}
