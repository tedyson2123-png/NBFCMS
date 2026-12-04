package com.ngo.nbfcms.service;

import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.entity.Referral;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
import com.ngo.nbfcms.repository.FeedbackCaseRepository;
import com.ngo.nbfcms.repository.ReferralRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReferralService {

    private final ReferralRepository     referralRepository;
    private final FeedbackCaseRepository feedbackCaseRepository;
    private final AuthService            authService;

    @Transactional
    public Referral createReferral(Long caseId, String organization,
                                   String contact, String reason,
                                   boolean followUp, String followUpNotes) {
        FeedbackCase fc = feedbackCaseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("FeedbackCase", "id", caseId));

        return referralRepository.save(Referral.builder()
                .feedbackCase(fc)
                .referredBy(authService.getCurrentUser())
                .referredToOrganization(organization)
                .referredToContact(contact)
                .reason(reason)
                .followUpRequired(followUp)
                .followUpNotes(followUpNotes)
                .build());
    }

    @Transactional(readOnly = true)
    public List<Referral> getReferralsByCase(Long caseId) {
        return referralRepository.findByFeedbackCaseId(caseId);
    }

    @Transactional(readOnly = true)
    public List<Referral> getPendingFollowUps() {
        return referralRepository.findByFollowUpRequiredTrue();
    }

    @Transactional
    public Referral updateFollowUpNotes(Long referralId, String notes) {
        Referral ref = referralRepository.findById(referralId)
                .orElseThrow(() -> new ResourceNotFoundException("Referral", "id", referralId));
        ref.setFollowUpNotes(notes);
        return referralRepository.save(ref);
    }
}
