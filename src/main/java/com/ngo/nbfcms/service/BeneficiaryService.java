package com.ngo.nbfcms.service;

import com.ngo.nbfcms.entity.Beneficiary;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
import com.ngo.nbfcms.repository.BeneficiaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;

    @Transactional(readOnly = true)
    public List<Beneficiary> getAll() {
        return beneficiaryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Beneficiary getById(Long id) {
        return beneficiaryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary", "id", id));
    }

    @Transactional(readOnly = true)
    public Beneficiary getByTrackingId(String trackingId) {
        return beneficiaryRepository.findByTrackingId(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Beneficiary", "trackingId", trackingId));
    }

    @Transactional
    public Beneficiary create(Beneficiary beneficiary) {
        if (beneficiary.getTrackingId() == null || beneficiary.getTrackingId().isBlank()) {
            beneficiary.setTrackingId(generateTrackingId());
        }
        return beneficiaryRepository.save(beneficiary);
    }

    @Transactional
    public Beneficiary update(Long id, Beneficiary updated) {
        Beneficiary existing = getById(id);
        existing.setFullName(updated.getFullName());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setDateOfBirth(updated.getDateOfBirth());
        existing.setGender(updated.getGender());
        existing.setAddress(updated.getAddress());
        existing.setNationalId(updated.getNationalId());
        return beneficiaryRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        beneficiaryRepository.delete(getById(id));
    }

    private String generateTrackingId() {
        return "TRK-" + (100000 + new Random().nextInt(900000));
    }
}
