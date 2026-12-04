package com.ngo.nbfcms.repository;

import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackCaseRepository extends JpaRepository<FeedbackCase, Long> {

    Optional<FeedbackCase> findByCaseNumber(String caseNumber);

    List<FeedbackCase> findByStatus(CaseStatus status);

    List<FeedbackCase> findByCaseType(CaseType caseType);

    List<FeedbackCase> findByBeneficiaryId(Long beneficiaryId);

    List<FeedbackCase> findByProgramId(Long programId);

    List<FeedbackCase> findByServiceId(Long serviceId);

    @Query("""
           SELECT fc
           FROM FeedbackCase fc
           JOIN fc.beneficiary b
           WHERE b.trackingId = :trackingId
           """)
    List<FeedbackCase> findByBeneficiaryTrackingId(
            @Param("trackingId") String trackingId);

    @Query("""
           SELECT COUNT(fc)
           FROM FeedbackCase fc
           WHERE fc.status = :status
           """)
    long countByStatus(@Param("status") CaseStatus status);

    @Query("""
           SELECT fc.caseType, COUNT(fc)
           FROM FeedbackCase fc
           GROUP BY fc.caseType
           """)
    List<Object[]> countGroupedByCaseType();

    @Query("""
           SELECT fc.status, COUNT(fc)
           FROM FeedbackCase fc
           GROUP BY fc.status
           """)
    List<Object[]> countGroupedByStatus();

    @Query("""
           SELECT fc.priorityLevel, COUNT(fc)
           FROM FeedbackCase fc
           GROUP BY fc.priorityLevel
           """)
    List<Object[]> countGroupedByPriority();

    @Query("""
           SELECT p.name, COUNT(fc)
           FROM FeedbackCase fc
           JOIN fc.program p
           GROUP BY p.name
           """)
    List<Object[]> countGroupedByProgram();

    /**
     * Average resolution days
     */
    @Query(value = """
        SELECT COALESCE(
            AVG(EXTRACT(EPOCH FROM (resolved_at - submitted_at)) / 86400.0),
            0.0
        )
        FROM feedback_cases
        WHERE resolved_at IS NOT NULL
        """, nativeQuery = true)
    double averageResolutionDays();

    /**
     * Overdue cases
     */
    @Query("""
           SELECT fc
           FROM FeedbackCase fc
           WHERE fc.status IN :statuses
           AND fc.submittedAt < :cutoff
           ORDER BY fc.submittedAt ASC
           """)
    List<FeedbackCase> findOverdueCases(
            @Param("cutoff") LocalDateTime cutoff,
            @Param("statuses") List<CaseStatus> statuses);
}