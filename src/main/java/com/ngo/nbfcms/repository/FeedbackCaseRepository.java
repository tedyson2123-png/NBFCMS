package com.ngo.nbfcms.repository;

import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackCaseRepository extends JpaRepository<FeedbackCase, Long> {
    Optional<FeedbackCase> findByCaseNumber(String caseNumber);
    List<FeedbackCase> findByStatus(CaseStatus status);
    List<FeedbackCase> findByCaseType(CaseType caseType);
    List<FeedbackCase> findByBeneficiaryId(Long beneficiaryId);
    List<FeedbackCase> findByProgramId(Long programId);

    @Query("SELECT fc FROM FeedbackCase fc JOIN fc.beneficiary b WHERE b.trackingId = :trackingId")
    List<FeedbackCase> findByBeneficiaryTrackingId(@Param("trackingId") String trackingId);

    @Query("SELECT COUNT(fc) FROM FeedbackCase fc WHERE fc.status = :status")
    long countByStatus(@Param("status") CaseStatus status);

    @Query("SELECT fc.caseType, COUNT(fc) FROM FeedbackCase fc GROUP BY fc.caseType")
    List<Object[]> countGroupedByCaseType();

    @Query("SELECT fc.status, COUNT(fc) FROM FeedbackCase fc GROUP BY fc.status")
    List<Object[]> countGroupedByStatus();

    @Query("SELECT fc.priorityLevel, COUNT(fc) FROM FeedbackCase fc GROUP BY fc.priorityLevel")
    List<Object[]> countGroupedByPriority();

    @Query("SELECT p.name, COUNT(fc) FROM FeedbackCase fc JOIN fc.program p GROUP BY p.name")
    List<Object[]> countGroupedByProgram();
}
