package io.github.dwchambers91.goals;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(GoalService.class)
class GoalServiceTest {

    @Autowired
    private GoalService service;

    @Test
    void startsWithNoGoals() {
        assertThat(service.findAll()).isEmpty();
    }

    @Test
    void createAssignsIncreasingIds() {
        Goal first = service.create(sampleGoal("First"));
        Goal second = service.create(sampleGoal("Second"));

        assertThat(first.id()).isNotNull();
        assertThat(second.id()).isGreaterThan(first.id());
    }

    @Test
    void findAllReturnsGoalsInIdOrder() {
        service.create(sampleGoal("First"));
        service.create(sampleGoal("Second"));

        assertThat(service.findAll())
                .extracting(Goal::name)
                .containsExactly("First", "Second");
    }

    @Test
    void findByIdReturnsTheGoalOrNothing() {
        Goal saved = service.create(sampleGoal("First"));

        assertThat(service.findById(saved.id())).contains(saved);
        assertThat(service.findById(99L)).isEmpty();
    }

    private static Goal sampleGoal(String name) {
        return new Goal(null, name, 35,
                new BigDecimal("1200000"),
                60,
                new BigDecimal("85000"),
                new BigDecimal("1500"));
    }
}