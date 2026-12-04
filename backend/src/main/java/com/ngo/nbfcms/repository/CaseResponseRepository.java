package com.ngo.nbfcms.repository;

import com.ngo.nbfcms.entity.CaseResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaseResponseRepository extends JpaRepository<CaseResponse, Long> {

    List<CaseResponse> findByFeedbackCaseIdOrderByRespondedAtAsc(Long caseId);

    List<CaseResponse> findByFeedbackCaseIdAndInternalFalseOrderByRespondedAtAsc(Long caseId);
}
