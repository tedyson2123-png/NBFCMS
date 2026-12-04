package com.ngo.nbfcms.service;

import com.ngo.nbfcms.dto.CaseResponseRequest;
import com.ngo.nbfcms.entity.CaseResponse;
import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.entity.User;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
import com.ngo.nbfcms.repository.CaseResponseRepository;
import com.ngo.nbfcms.repository.FeedbackCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CaseResponseService {

    private final CaseResponseRepository caseResponseRepository;
    private final FeedbackCaseRepository feedbackCaseRepository;
    private final AuthService authService;

    @Transactional
    public CaseResponse addResponse(Long caseId, CaseResponseRequest request) {
        FeedbackCase feedbackCase = feedbackCaseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("FeedbackCase", "id", caseId));

        User currentUser = authService.getCurrentUser();

        // Move case to IN_PROGRESS on first staff response
        if (feedbackCase.getStatus() == CaseStatus.SUBMITTED
                || feedbackCase.getStatus() == CaseStatus.ASSIGNED) {
            feedbackCase.setStatus(CaseStatus.IN_PROGRESS);
            feedbackCaseRepository.save(feedbackCase);
        }

        CaseResponse response = CaseResponse.builder()
                .feedbackCase(feedbackCase)
                .responder(currentUser)
                .message(request.getMessage())
                .internal(request.isInternal())
                .build();

        return caseResponseRepository.save(response);
    }

    @Transactional(readOnly = true)
    public List<CaseResponse> getResponsesForCase(Long caseId, boolean includeInternal) {
        if (includeInternal) {
            return caseResponseRepository.findByFeedbackCaseIdOrderByRespondedAtAsc(caseId);
        }
        return caseResponseRepository.findByFeedbackCaseIdAndInternalFalseOrderByRespondedAtAsc(caseId);
    }
}
