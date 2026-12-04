package com.ngo.nbfcms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "referrals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Referral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    @JsonIgnoreProperties({"responses","attachments","auditLogs","beneficiary","program","service","hibernateLazyInitializer"})
    private FeedbackCase feedbackCase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referred_by_id", nullable = false)
    @JsonIgnoreProperties({"password","authorities","hibernateLazyInitializer"})
    private User referredBy;

    @Column(name = "referred_to_organization", nullable = false, length = 200)
    private String referredToOrganization;

    @Column(name = "referred_to_contact", length = 150)
    private String referredToContact;

    @Column(length = 500)
    private String reason;

    @Column(name = "follow_up_required", nullable = false)
    @Builder.Default
    private boolean followUpRequired = false;

    @Column(name = "follow_up_notes", columnDefinition = "TEXT")
    private String followUpNotes;

    @Column(name = "referred_at", nullable = false, updatable = false)
    private LocalDateTime referredAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        referredAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
