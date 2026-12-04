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

    private final CaseResponseRepository  caseResponseRepository;
    private final FeedbackCaseRepository  feedbackCaseRepository;
    private final AuthService             authService;

    @Transactional
    public CaseResponse addResponse(Long caseId, CaseResponseRequest request) {
        FeedbackCase fc = feedbackCaseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("FeedbackCase", "id", caseId));

        User responder = authService.getCurrentUser();

        // Auto-advance status on first staff reply
        if (fc.getStatus() == CaseStatus.SUBMITTED || fc.getStatus() == CaseStatus.ASSIGNED) {
            fc.setStatus(CaseStatus.IN_PROGRESS);
            feedbackCaseRepository.save(fc);
        }

        CaseResponse response = CaseResponse.builder()
                .feedbackCase(fc)
                .responder(responder)
                .message(request.getMessage())
                .internal(request.isInternal())
                .build();

        return caseResponseRepository.save(response);
    }

    @Transactional(readOnly = true)
    public List<CaseResponse> getResponses(Long caseId, boolean includeInternal) {
        return includeInternal
                ? caseResponseRepository.findByFeedbackCaseIdOrderByRespondedAtAsc(caseId)
                : caseResponseRepository.findByFeedbackCaseIdAndInternalFalseOrderByRespondedAtAsc(caseId);
    }
}
