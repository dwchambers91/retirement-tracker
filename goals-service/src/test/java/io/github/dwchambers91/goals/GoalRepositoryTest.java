package io.github.dwchambers91.goals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// jpa slice test only starts entities repositories and an embedded database
// it swaps in a throwaway h2 with a random name so it never touches a real database
// every test rolls back at the end
// checks the entity mapping and the repository work against real sql
@DataJpaTest
class GoalRepositoryTest {

    @Autowired
    private GoalRepository repository;

    private GoalEntity sampleGoal(String name) {
        return new GoalEntity(name, 30, new BigDecimal("1000000.00"), 65,
                new BigDecimal("25000.00"), new BigDecimal("500.00"));
    }

    // save should fill in the id from the database
    // the findById here doesnt run a select in the log because the entity is still in the
    // persistence context (first level cache) from the save in the same transaction
    @Test
    void saveAssignsIdAndCanBeFoundAgain() {
        GoalEntity saved = repository.save(sampleGoal("Retire at 65"));

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(GoalEntity::getName)
                .isEqualTo("Retire at 65");
    }

    // Sort.by("id") turns into ORDER BY id in the sql
    @Test
    void findAllSortedById() {
        repository.save(sampleGoal("First"));
        repository.save(sampleGoal("Second"));

        List<GoalEntity> all = repository.findAll(Sort.by("id"));

        assertThat(all).extracting(GoalEntity::getName)
                .containsExactly("First", "Second");
    }
}
