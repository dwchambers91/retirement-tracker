package io.github.dwchambers91.goals;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;


// tests the real service against a real h2 database instead of mocking the repository
// mocking the repository would mostly just check that i called save
// DataJpaTest only loads jpa stuff so Service classes get skipped
// thats why Import adds GoalService into the test
// each test runs in a transaction that rolls back at the end so tests dont see each others data
@DataJpaTest
@Import(GoalService.class)
class GoalServiceTest {

    @Autowired
    private GoalService service;

    // the jpa object that manages entities for the current transaction
    // i use it to flush and clear so tests read from the database not the cache
    @Autowired
    private EntityManager entityManager;

    @Test
    void startsWithNoGoals() {
        assertThat(service.findAll()).isEmpty();
    }

    // no exact id checks like isEqualTo(1L)
    // the rollback doesnt reset the identity counter so ids depend on which tests ran first
    // just check the second id is bigger than the first
    @Test
    void createAssignsIncreasingIds() {
        Goal first = service.create(sampleGoal("First"));
        Goal second = service.create(sampleGoal("Second"));

        assertThat(first.id()).isNotNull();
        assertThat(second.id()).isGreaterThan(first.id());
    }

    // extracting pulls out just the names so i can check the order
    @Test
    void findAllReturnsGoalsInIdOrder() {
        service.create(sampleGoal("First"));
        service.create(sampleGoal("Second"));

        assertThat(service.findAll())
                .extracting(Goal::name)
                .containsExactly("First", "Second");
    }

    // contains(saved) works because records get equals for free
    // it passes even though 1500 vs 1500.00 have different scales because inside one transaction
    // findById returns the same cached object save did (first level cache) without querying the db
    @Test
    void findByIdReturnsTheGoalOrNothing() {
        Goal saved = service.create(sampleGoal("First"));

        assertThat(service.findById(saved.id())).contains(saved);
        assertThat(service.findById(99L)).isEmpty();
    }

    // flush sends the UPDATE sql now and clear empties the first level cache
    // so findById has to run a real SELECT and this proves the update hit the database
    // isEqualByComparingTo ignores scale since the db gives back 2000000.00 not 2000000
    @Test
    void updateChangesTheSavedGoal() {
        Goal saved = service.create(sampleGoal("Old name"));
        GoalRequest changes = new GoalRequest("New name", 40,
                new BigDecimal("2000000"), 67,
                new BigDecimal("90000"), new BigDecimal("2000"));

        service.update(saved.id(), changes);
        entityManager.flush();
        entityManager.clear();

        Goal reloaded = service.findById(saved.id()).orElseThrow();
        assertThat(reloaded.name()).isEqualTo("New name");
        assertThat(reloaded.targetAge()).isEqualTo(67);
        assertThat(reloaded.targetAmount()).isEqualByComparingTo("2000000");
    }

    // a missing id gives an empty optional instead of an exception
    @Test
    void updateReturnsEmptyForMissingId() {
        assertThat(service.update(99L, sampleGoal("Nope"))).isEmpty();
    }

    @Test
    void deleteRemovesTheGoal() {
        Goal saved = service.create(sampleGoal("Delete me"));

        assertThat(service.delete(saved.id())).isTrue();
        assertThat(service.findById(saved.id())).isEmpty();
    }

    @Test
    void deleteReturnsFalseForMissingId() {
        assertThat(service.delete(99L)).isFalse();
    }

    // helper so every test builds the same request
    // when create switched from Goal to GoalRequest this was the only thing i had to change
    private static GoalRequest sampleGoal(String name) {
        return new GoalRequest(name, 35,
                new BigDecimal("1200000"),
                60,
                new BigDecimal("85000"),
                new BigDecimal("1500"));
    }


}
