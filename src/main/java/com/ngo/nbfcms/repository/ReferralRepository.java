package com.ngo.nbfcms.repository;

import com.ngo.nbfcms.entity.Referral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferralRepository extends JpaRepository<Referral, Long> {

    List<Referral> findByFeedbackCaseId(Long caseId);

    List<Referral> findByReferredById(Long userId);

    List<Referral> findByFollowUpRequiredTrue();
}
