package com.ngo.nbfcms.service;

import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.entity.Resolution;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
import com.ngo.nbfcms.repository.FeedbackCaseRepository;
import com.ngo.nbfcms.repository.ResolutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ResolutionService {

    private final ResolutionRepository   resolutionRepository;
    private final FeedbackCaseRepository feedbackCaseRepository;
    private final AuthService            authService;

    @Transactional
    public Resolution resolveCase(Long caseId, String summary,
                                  String actionTaken, Boolean satisfied) {
        FeedbackCase fc = feedbackCaseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("FeedbackCase", "id", caseId));

        if (resolutionRepository.existsByFeedbackCaseId(caseId)) {
            throw new IllegalArgumentException("Case " + caseId + " is already resolved.");
        }

        fc.setStatus(CaseStatus.RESOLVED);
        feedbackCaseRepository.save(fc);

        return resolutionRepository.save(Resolution.builder()
                .feedbackCase(fc)
                .resolvedBy(authService.getCurrentUser())
                .summary(summary)
                .actionTaken(actionTaken)
                .beneficiarySatisfied(satisfied)
                .build());
    }

    @Transactional(readOnly = true)
    public Resolution getResolutionByCaseId(Long caseId) {
        return resolutionRepository.findByFeedbackCaseId(caseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resolution not found for case id: " + caseId));
    }
}
