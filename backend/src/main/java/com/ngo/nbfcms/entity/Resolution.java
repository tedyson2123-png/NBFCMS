package com.ngo.nbfcms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "resolutions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resolution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false, unique = true)
    @JsonIgnoreProperties({"responses","attachments","auditLogs","beneficiary","program","service","hibernateLazyInitializer"})
    private FeedbackCase feedbackCase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by_id", nullable = false)
    @JsonIgnoreProperties({"password","authorities","hibernateLazyInitializer"})
    private User resolvedBy;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(name = "action_taken", columnDefinition = "TEXT")
    private String actionTaken;

    @Column(name = "beneficiary_satisfied")
    private Boolean beneficiarySatisfied;

    @Column(name = "resolved_at", nullable = false, updatable = false)
    private LocalDateTime resolvedAt;

    @PrePersist
    protected void onCreate() {
        resolvedAt = LocalDateTime.now();
    }
}
