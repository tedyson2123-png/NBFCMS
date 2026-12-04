package com.ngo.nbfcms.dto;

import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import com.ngo.nbfcms.enums.PriorityLevel;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Outbound payload sent to the internal portal (admin / officer views).
 * Includes beneficiary name and assignment details not shown to public callers.
 */
@Data
@Builder
public class FeedbackCaseResponse {

    private Long id;
    private String caseNumber;

    // Beneficiary
    private Long beneficiaryId;
    private String beneficiaryName;
    private String beneficiaryPhone;
    private String beneficiaryTrackingId;

    // Classification
    private CaseType caseType;
    private CaseStatus status;
    private PriorityLevel priorityLevel;
    private String subject;
    private String description;
    private boolean anonymous;

    // Program / Service
    private Long programId;
    private String programName;
    private Long serviceId;
    private String serviceName;

    // Timestamps
    private LocalDateTime submittedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime updatedAt;

    // Assigned officer name (nullable)
    private String assignedOfficerName;
}
