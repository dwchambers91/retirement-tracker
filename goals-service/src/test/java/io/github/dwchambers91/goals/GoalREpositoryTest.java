package io.github.dwchambers91.goals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class GoalRepositoryTest {

    @Autowired
    private GoalRepository repository;

    private GoalEntity sampleGoal(String name) {
        return new GoalEntity(name, 30, new BigDecimal("1000000.00"), 65,
                new BigDecimal("25000.00"), new BigDecimal("500.00"));
    }

    @Test
    void saveAssignsIdAndCanBeFoundAgain() {
        GoalEntity saved = repository.save(sampleGoal("Retire at 65"));

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(GoalEntity::getName)
                .isEqualTo("Retire at 65");
    }

    @Test
    void findAllSortedById() {
        repository.save(sampleGoal("First"));
        repository.save(sampleGoal("Second"));

        List<GoalEntity> all = repository.findAll(Sort.by("id"));

        assertThat(all).extracting(GoalEntity::getName)
                .containsExactly("First", "Second");
    }
}