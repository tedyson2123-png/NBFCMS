package com.ngo.nbfcms.service;

import com.ngo.nbfcms.entity.Program;
import com.ngo.nbfcms.entity.Service;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
import com.ngo.nbfcms.repository.ProgramRepository;
import com.ngo.nbfcms.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ProgramService {

    private final ProgramRepository programRepository;
    private final ServiceRepository serviceRepository;

    public List<Program> getAllPrograms() {
        return programRepository.findAll();
    }

    public List<Program> getActivePrograms() {
        return programRepository.findByActiveTrue();
    }

    public Program getProgramById(Long id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", id));
    }

    public Program createProgram(Program program) {
        if (programRepository.existsByName(program.getName())) {
            throw new IllegalArgumentException("Program already exists with name: " + program.getName());
        }
        return programRepository.save(program);
    }

    public Program updateProgram(Long id, Program updated) {
        Program existing = getProgramById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        existing.setActive(updated.isActive());
        return programRepository.save(existing);
    }

    public void deleteProgram(Long id) {
        Program program = getProgramById(id);
        programRepository.delete(program);
    }

    public List<Service> getServicesByProgram(Long programId) {
        return serviceRepository.findByProgramIdAndActiveTrue(programId);
    }

    public Service addService(Long programId, Service service) {
        Program program = getProgramById(programId);
        service.setProgram(program);
        return serviceRepository.save(service);
    }
}
