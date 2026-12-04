package com.ngo.nbfcms.dto;

import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import com.ngo.nbfcms.enums.PriorityLevel;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Flat DTO for FeedbackCase list/detail responses.
 * Avoids Jackson lazy-loading issues and exposes flat beneficiary fields.
 */
@Data
@Builder
public class FeedbackCaseDTO {

    private Long id;
    private String caseNumber;

    // Flat beneficiary fields
    private Long beneficiaryId;
    private String beneficiaryName;
    private String beneficiaryPhone;
    private String beneficiaryEmail;
    private String trackingId;

    // Program / service
    private Long programId;
    private String programName;
    private Long serviceId;
    private String serviceName;

    private CaseType caseType;
    private CaseStatus status;
    private PriorityLevel priorityLevel;
    private String subject;
    private String description;
    private boolean anonymous;

    private LocalDateTime submittedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime updatedAt;

    /** Name of the currently-active assigned officer (null if unassigned). */
    private String assignedOfficerName;

    /** Factory: build from JPA entity (safe — all fields accessed directly). */
    public static FeedbackCaseDTO from(FeedbackCase fc) {
        return FeedbackCaseDTO.builder()
                .id(fc.getId())
                .caseNumber(fc.getCaseNumber())
                .beneficiaryId(fc.getBeneficiary() != null ? fc.getBeneficiary().getId() : null)
                .beneficiaryName(fc.getBeneficiary() != null ? fc.getBeneficiary().getFullName() : null)
                .beneficiaryPhone(fc.getBeneficiary() != null ? fc.getBeneficiary().getPhone() : null)
                .beneficiaryEmail(fc.getBeneficiary() != null ? fc.getBeneficiary().getEmail() : null)
                .trackingId(fc.getBeneficiary() != null ? fc.getBeneficiary().getTrackingId() : null)
                .programId(fc.getProgram() != null ? fc.getProgram().getId() : null)
                .programName(fc.getProgram() != null ? fc.getProgram().getName() : null)
                .serviceId(fc.getService() != null ? fc.getService().getId() : null)
                .serviceName(fc.getService() != null ? fc.getService().getName() : null)
                .caseType(fc.getCaseType())
                .status(fc.getStatus())
                .priorityLevel(fc.getPriorityLevel())
                .subject(fc.getSubject())
                .description(fc.isAnonymous() ? "[Anonymous submission]" : fc.getDescription())
                .anonymous(fc.isAnonymous())
                .submittedAt(fc.getSubmittedAt())
                .resolvedAt(fc.getResolvedAt())
                .updatedAt(fc.getUpdatedAt())
                .build();
    }
}
