package com.jasondellapenna.capstone;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOwnerOrderByDueAtAsc(User owner);
    Optional<Project> findByIdAndOwner(Long id, User owner);
    List<Project> findAllByOrderByDueAtAsc();
}