package com.ngo.nbfcms.repository;

import com.ngo.nbfcms.entity.CaseAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CaseAssignmentRepository extends JpaRepository<CaseAssignment, Long> {

    List<CaseAssignment> findByFeedbackCaseId(Long caseId);

    List<CaseAssignment> findByAssignedToId(Long userId);

    List<CaseAssignment> findByFeedbackCaseIdAndActiveTrue(Long caseId);

    Optional<CaseAssignment> findByFeedbackCaseIdAndAssignedToIdAndActiveTrue(
            Long caseId, Long userId);
}
