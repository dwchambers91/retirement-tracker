package io.github.dwchambers91.goals;

import org.springframework.data.jpa.repository.JpaRepository;

// i only write the interface and spring data generates the class at startup
// JpaRepository gives me save findById findAll deleteById existsById count sorting and paging
// the generics are the entity type and the id type
public interface GoalRepository extends JpaRepository<GoalEntity, Long> {
}
