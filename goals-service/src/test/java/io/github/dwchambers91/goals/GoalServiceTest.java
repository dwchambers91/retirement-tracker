package io.github.dwchambers91.goals;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GoalServiceTest {

    private GoalService service;

    @BeforeEach
    void setUp() {
        service = new GoalService();
    }

    @Test
    void startsWithNoGoals() {
        assertThat(service.findAll()).isEmpty();
    }

    @Test
    void createAssignsIncreasingIds() {
        Goal first = service.create(sampleGoal("First"));
        Goal second = service.create(sampleGoal("Second"));

        assertThat(first.id()).isEqualTo(1L);
        assertThat(second.id()).isEqualTo(2L);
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