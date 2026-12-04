package com.ngo.nbfcms.service;

import com.ngo.nbfcms.dto.FeedbackCaseResponse;
import com.ngo.nbfcms.entity.CaseAuditLog;
import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.entity.User;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
import com.ngo.nbfcms.repository.CaseAssignmentRepository;
import com.ngo.nbfcms.repository.FeedbackCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackCaseService {

    private final FeedbackCaseRepository    feedbackCaseRepository;
    private final CaseAssignmentRepository  assignmentRepository;
    private final AuthService               authService;

    @Transactional(readOnly = true)
    public List<FeedbackCaseResponse> getAllCases() {
        return feedbackCaseRepository.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FeedbackCaseResponse getCaseById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<FeedbackCaseResponse> getCasesByStatus(CaseStatus status) {
        return feedbackCaseRepository.findByStatus(status)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeedbackCaseResponse> getCasesByType(CaseType type) {
        return feedbackCaseRepository.findByCaseType(type)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public FeedbackCaseResponse updateStatus(Long caseId, CaseStatus newStatus) {
        FeedbackCase fc = findOrThrow(caseId);
        User actor      = authService.getCurrentUser();

        CaseStatus old = fc.getStatus();
        fc.setStatus(newStatus);
        if (newStatus == CaseStatus.RESOLVED || newStatus == CaseStatus.CLOSED) {
            fc.setResolvedAt(LocalDateTime.now());
        }

        fc.getAuditLogs().add(CaseAuditLog.builder()
                .feedbackCase(fc)
                .changedBy(actor)
                .action("STATUS_CHANGE")
                .fieldChanged("status")
                .oldValue(old.name())
                .newValue(newStatus.name())
                .build());

        return toResponse(feedbackCaseRepository.save(fc));
    }

    @Transactional
    public void deleteCase(Long id) {
        feedbackCaseRepository.delete(findOrThrow(id));
    }

    // ---- helpers ----

    private FeedbackCase findOrThrow(Long id) {
        return feedbackCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FeedbackCase", "id", id));
    }

    private FeedbackCaseResponse toResponse(FeedbackCase fc) {
        // Resolve the active assignee name (if any)
        String officerName = assignmentRepository
                .findByFeedbackCaseIdAndActiveTrue(fc.getId())
                .stream()
                .findFirst()
                .map(a -> a.getAssignedTo().getFullName())
                .orElse(null);

        return FeedbackCaseResponse.builder()
                .id(fc.getId())
                .caseNumber(fc.getCaseNumber())
                .beneficiaryId(fc.getBeneficiary().getId())
                .beneficiaryName(fc.getBeneficiary().getFullName())
                .beneficiaryPhone(fc.getBeneficiary().getPhone())
                .beneficiaryTrackingId(fc.getBeneficiary().getTrackingId())
                .caseType(fc.getCaseType())
                .status(fc.getStatus())
                .priorityLevel(fc.getPriorityLevel())
                .subject(fc.getSubject())
                .description(fc.getDescription())
                .anonymous(fc.isAnonymous())
                .programId(fc.getProgram()  != null ? fc.getProgram().getId()   : null)
                .programName(fc.getProgram() != null ? fc.getProgram().getName() : null)
                .serviceId(fc.getService()  != null ? fc.getService().getId()   : null)
                .serviceName(fc.getService() != null ? fc.getService().getName() : null)
                .submittedAt(fc.getSubmittedAt())
                .resolvedAt(fc.getResolvedAt())
                .updatedAt(fc.getUpdatedAt())
                .assignedOfficerName(officerName)
                .build();
    }
}
