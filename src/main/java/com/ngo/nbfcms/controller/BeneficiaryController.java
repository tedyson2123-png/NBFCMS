package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.entity.Beneficiary;
import com.ngo.nbfcms.service.BeneficiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER')")
    public ResponseEntity<List<Beneficiary>> getAll() {
        return ResponseEntity.ok(beneficiaryService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER')")
    public ResponseEntity<Beneficiary> getById(@PathVariable Long id) {
        return ResponseEntity.ok(beneficiaryService.getById(id));
    }

    @GetMapping("/tracking/{trackingId}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER')")
    public ResponseEntity<Beneficiary> getByTrackingId(@PathVariable String trackingId) {
        return ResponseEntity.ok(beneficiaryService.getByTrackingId(trackingId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER')")
    public ResponseEntity<Beneficiary> create(@RequestBody Beneficiary beneficiary) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(beneficiaryService.create(beneficiary));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER')")
    public ResponseEntity<Beneficiary> update(@PathVariable Long id,
                                              @RequestBody Beneficiary beneficiary) {
        return ResponseEntity.ok(beneficiaryService.update(id, beneficiary));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        beneficiaryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
