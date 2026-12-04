package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.entity.Program;
import com.ngo.nbfcms.entity.Service;
import com.ngo.nbfcms.service.ProgramService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/programs")
@RequiredArgsConstructor
public class ProgramController {

    private final ProgramService programService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROGRAM_MANAGER','CASE_MANAGER')")
    public ResponseEntity<List<Program>> getAll() {
        return ResponseEntity.ok(programService.getAllPrograms());
    }

    @GetMapping("/active")
    public ResponseEntity<List<Program>> getActive() {
        return ResponseEntity.ok(programService.getActivePrograms());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROGRAM_MANAGER','CASE_MANAGER')")
    public ResponseEntity<Program> getById(@PathVariable Long id) {
        return ResponseEntity.ok(programService.getProgramById(id));
    }

    @GetMapping("/{id}/services")
    public ResponseEntity<List<Service>> getServices(@PathVariable Long id) {
        return ResponseEntity.ok(programService.getServicesByProgram(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROGRAM_MANAGER')")
    public ResponseEntity<Program> create(@RequestBody Program program) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(programService.createProgram(program));
    }

    @PostMapping("/{id}/services")
    @PreAuthorize("hasAnyRole('ADMIN','PROGRAM_MANAGER')")
    public ResponseEntity<Service> addService(@PathVariable Long id,
                                              @RequestBody Service service) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(programService.createService(id, service));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROGRAM_MANAGER')")
    public ResponseEntity<Program> update(@PathVariable Long id,
                                          @RequestBody Program program) {
        return ResponseEntity.ok(programService.updateProgram(id, program));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        programService.deleteProgram(id);
        return ResponseEntity.noContent().build();
    }
}
