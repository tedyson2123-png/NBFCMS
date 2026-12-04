package com.ngo.nbfcms.repository;

import com.ngo.nbfcms.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    Optional<Beneficiary> findByTrackingId(String trackingId);

    Optional<Beneficiary> findByPhone(String phone);

    Optional<Beneficiary> findByEmail(String email);

    Optional<Beneficiary> findByNationalId(String nationalId);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByNationalId(String nationalId);
}
