package com.ngo.nbfcms.service;

import com.ngo.nbfcms.entity.Program;
import com.ngo.nbfcms.entity.Service;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
import com.ngo.nbfcms.repository.ProgramRepository;
import com.ngo.nbfcms.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ProgramService {

    private final ProgramRepository programRepository;
    private final ServiceRepository serviceRepository;

    @Transactional(readOnly = true)
    public List<Program> getAllPrograms() {
        return programRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Program> getActivePrograms() {
        return programRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public Program getProgramById(Long id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", id));
    }

    @Transactional
    public Program createProgram(Program program) {
        if (programRepository.existsByName(program.getName())) {
            throw new IllegalArgumentException(
                    "Program already exists: " + program.getName());
        }
        return programRepository.save(program);
    }

    @Transactional
    public Program updateProgram(Long id, Program updated) {
        Program existing = getProgramById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        existing.setActive(updated.isActive());
        return programRepository.save(existing);
    }

    @Transactional
    public void deleteProgram(Long id) {
        programRepository.delete(getProgramById(id));
    }

    @Transactional(readOnly = true)
    public List<Service> getServicesByProgram(Long programId) {
        return serviceRepository.findByProgramIdAndActiveTrue(programId);
    }

    @Transactional
    public Service createService(Long programId, Service service) {
        Program program = getProgramById(programId);
        service.setProgram(program);
        return serviceRepository.save(service);
    }
}
