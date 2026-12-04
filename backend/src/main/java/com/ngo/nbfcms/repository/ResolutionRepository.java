package com.ngo.nbfcms.repository;

import com.ngo.nbfcms.entity.Resolution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResolutionRepository extends JpaRepository<Resolution, Long> {

    Optional<Resolution> findByFeedbackCaseId(Long caseId);

    boolean existsByFeedbackCaseId(Long caseId);
}
