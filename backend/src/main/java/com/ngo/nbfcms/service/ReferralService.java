package com.ngo.nbfcms.service;

import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.entity.Referral;
import com.ngo.nbfcms.entity.User;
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

    private final ReferralRepository referralRepository;
    private final FeedbackCaseRepository feedbackCaseRepository;
    private final AuthService authService;

    @Transactional
    public Referral createReferral(Long caseId, String referredToOrganization,
                                   String referredToContact, String reason,
                                   boolean followUpRequired, String followUpNotes) {
        FeedbackCase feedbackCase = feedbackCaseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("FeedbackCase", "id", caseId));

        User currentUser = authService.getCurrentUser();

        Referral referral = Referral.builder()
                .feedbackCase(feedbackCase)
                .referredBy(currentUser)
                .referredToOrganization(referredToOrganization)
                .referredToContact(referredToContact)
                .reason(reason)
                .followUpRequired(followUpRequired)
                .followUpNotes(followUpNotes)
                .build();

        return referralRepository.save(referral);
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
        Referral referral = referralRepository.findById(referralId)
                .orElseThrow(() -> new ResourceNotFoundException("Referral", "id", referralId));
        referral.setFollowUpNotes(notes);
        return referralRepository.save(referral);
    }
}
