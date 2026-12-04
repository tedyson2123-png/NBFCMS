package com.ngo.nbfcms.service;

import com.ngo.nbfcms.dto.FeedbackCaseDTO;
import com.ngo.nbfcms.entity.CaseAuditLog;
import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.entity.User;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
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

    private final FeedbackCaseRepository feedbackCaseRepository;
    private final AuthService authService;

    // ---- Raw entity access (used internally) ----

    @Transactional(readOnly = true)
    public FeedbackCase getCaseById(Long id) {
        return feedbackCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FeedbackCase", "id", id));
    }

    // ---- DTO-returning methods (used by controllers) ----

    @Transactional(readOnly = true)
    public List<FeedbackCaseDTO> getAllCasesAsDTO() {
        return feedbackCaseRepository.findAll().stream()
                .map(FeedbackCaseDTO::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FeedbackCaseDTO getCaseByIdAsDTO(Long id) {
        return FeedbackCaseDTO.from(getCaseById(id));
    }

    @Transactional(readOnly = true)
    public List<FeedbackCaseDTO> getCasesByStatusAsDTO(CaseStatus status) {
        return feedbackCaseRepository.findByStatus(status).stream()
                .map(FeedbackCaseDTO::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeedbackCaseDTO> getCasesByTypeAsDTO(CaseType type) {
        return feedbackCaseRepository.findByCaseType(type).stream()
                .map(FeedbackCaseDTO::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public FeedbackCase updateCaseStatus(Long caseId, CaseStatus newStatus) {
        FeedbackCase feedbackCase = getCaseById(caseId);
        User currentUser = authService.getCurrentUser();

        CaseStatus oldStatus = feedbackCase.getStatus();
        feedbackCase.setStatus(newStatus);

        if (newStatus == CaseStatus.RESOLVED || newStatus == CaseStatus.CLOSED) {
            feedbackCase.setResolvedAt(LocalDateTime.now());
        }

        // Append audit log
        CaseAuditLog log = CaseAuditLog.builder()
                .feedbackCase(feedbackCase)
                .changedBy(currentUser)
                .action("STATUS_CHANGE")
                .fieldChanged("status")
                .oldValue(oldStatus.name())
                .newValue(newStatus.name())
                .build();
        feedbackCase.getAuditLogs().add(log);

        return feedbackCaseRepository.save(feedbackCase);
    }

    @Transactional
    public void deleteCase(Long id) {
        FeedbackCase feedbackCase = getCaseById(id);
        feedbackCaseRepository.delete(feedbackCase);
    }
}
