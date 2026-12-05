package io.github.dwchambers91.goals;

import jakarta.persistence.*;
import java.math.BigDecimal;

// this class maps to the goals table in the database
// it cant be a record because jpa needs a no arg constructor fields it can set
// and a non final class so hibernate can make proxy subclasses for lazy loading
// the Goal record is the api shape and this is the database shape so each can change on its own
@Entity
@Table(name = "goals")
public class GoalEntity {

    // primary key
    // IDENTITY means the database auto increments the id (replaced my old AtomicLong)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nullable false makes the column NOT NULL
    // length 100 is the hard limit in the db the business rule of 50 lives in GoalRequest
    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private int currentAge;

    // precision 15 scale 2 makes a DECIMAL(15,2) column
    // 13 digits before the decimal and exactly 2 for cents
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal targetAmount;

    @Column(nullable = false)
    private int targetAge;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal currentSavings;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyContribution;

    // hibernate makes an empty object with this then fills in the fields
    // protected so my own code doesnt use it by accident
    protected GoalEntity() {
        // required by JPA
    }

    // constructor for new goals with no id since the database assigns it on save
    public GoalEntity(String name, int currentAge, BigDecimal targetAmount, int targetAge,
                      BigDecimal currentSavings, BigDecimal monthlyContribution) {
        this.name = name;
        this.currentAge = currentAge;
        this.targetAmount = targetAmount;
        this.targetAge = targetAge;
        this.currentSavings = currentSavings;
        this.monthlyContribution = monthlyContribution;
    }

    // entity to record so the database class never leaks out as json
    public Goal toGoal() {
        return new Goal(id, name, currentAge, targetAmount, targetAge,
                currentSavings, monthlyContribution);
    }

    // changes all the fields at once from a validated request
    // one method instead of a setter for every field so changes stay controlled
    // the id never changes
    public void update(GoalRequest request) {
        this.name = request.name();
        this.currentAge = request.currentAge();
        this.targetAmount = request.targetAmount();
        this.targetAge = request.targetAge();
        this.currentSavings = request.currentSavings();
        this.monthlyContribution = request.monthlyContribution();
    }

    // only the getters the tests need right now no setters on purpose
    public Long getId() { return id; }
    public String getName() { return name; }

    // request to entity going the other way
    // the Integer ages unbox to int here which is safe because validation already ruled out null
    public static GoalEntity fromRequest(GoalRequest request) {
        return new GoalEntity(request.name(), request.currentAge(), request.targetAmount(),
                request.targetAge(), request.currentSavings(), request.monthlyContribution());
    }
}
