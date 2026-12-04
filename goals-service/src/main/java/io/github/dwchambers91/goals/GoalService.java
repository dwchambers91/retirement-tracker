package io.github.dwchambers91.goals;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class GoalService {

    private final GoalRepository repository;

    public GoalService(GoalRepository repository) {
        this.repository = repository;
    }

    public List<Goal> findAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(GoalEntity::toGoal)
                .toList();
    }

    public Optional<Goal> findById(Long id) {
        return repository.findById(id).map(GoalEntity::toGoal);
    }

    @Transactional
    public Goal create(Goal goal) {
        return repository.save(GoalEntity.fromGoal(goal)).toGoal();
    }
}