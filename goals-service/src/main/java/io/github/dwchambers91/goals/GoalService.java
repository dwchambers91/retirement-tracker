package io.github.dwchambers91.goals;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// business layer between the controller and the repository
// the controller only knows these methods not how goals are stored
// thats why switching from the hashmap to jpa didnt change the controller or its tests
@Service
// every method is a read only transaction by default (spring's Transactional not jakarta's)
// methods that write override it below
@Transactional(readOnly = true)
public class GoalService {

    private final GoalRepository repository;

    // constructor injection spring passes in the repository it generated
    public GoalService(GoalRepository repository) {
        this.repository = repository;
    }

    // sorting happens in the database as ORDER BY id
    // then each entity gets mapped to the Goal record
    public List<Goal> findAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(GoalEntity::toGoal)
                .toList();
    }

    // Optional instead of null so the caller has to handle the not found case
    public Optional<Goal> findById(Long id) {
        return repository.findById(id).map(GoalEntity::toGoal);
    }

    // plain Transactional here because this one writes
    // if something fails inside the transaction everything rolls back together
    @Transactional
    public Goal create(GoalRequest request) {
        return repository.save(GoalEntity.fromRequest(request)).toGoal();
    }

    // findById gives back a managed entity hibernate is watching it
    // i just change its fields and theres no save call
    // when the transaction commits hibernate sees the change (dirty checking) and runs the UPDATE sql itself
    // Optional.empty means the id was not found so the controller can send 404
    @Transactional
    public Optional<Goal> update(Long id, GoalRequest request) {
        return repository.findById(id)
                .map(entity -> {
                    entity.update(request);
                    return entity.toGoal();
                });
    }

    // returns false if there's nothing to delete so the controller can send 404
    // deleteById by itself doesn't complain about a missing id so I check first
    @Transactional
    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
