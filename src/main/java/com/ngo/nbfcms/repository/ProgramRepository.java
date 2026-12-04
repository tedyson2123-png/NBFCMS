package com.ngo.nbfcms.repository;

import com.ngo.nbfcms.entity.Program;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgramRepository extends JpaRepository<Program, Long> {

    Optional<Program> findByName(String name);

    List<Program> findByActiveTrue();

    boolean existsByName(String name);
}
