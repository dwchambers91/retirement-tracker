package io.github.dwchambers91.goals;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "goals")
public class GoalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private int currentAge;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal targetAmount;

    @Column(nullable = false)
    private int targetAge;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal currentSavings;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyContribution;

    protected GoalEntity() {
        // required by JPA
    }

    public GoalEntity(String name, int currentAge, BigDecimal targetAmount, int targetAge,
                      BigDecimal currentSavings, BigDecimal monthlyContribution) {
        this.name = name;
        this.currentAge = currentAge;
        this.targetAmount = targetAmount;
        this.targetAge = targetAge;
        this.currentSavings = currentSavings;
        this.monthlyContribution = monthlyContribution;
    }

    public Goal toGoal() {
        return new Goal(id, name, currentAge, targetAmount, targetAge,
                currentSavings, monthlyContribution);
    }

    public Long getId() { return id; }
    public String getName() { return name; }

    public static GoalEntity fromGoal(Goal goal) {
        return new GoalEntity(goal.name(), goal.currentAge(), goal.targetAmount(),
                goal.targetAge(), goal.currentSavings(), goal.monthlyContribution());
    }
}