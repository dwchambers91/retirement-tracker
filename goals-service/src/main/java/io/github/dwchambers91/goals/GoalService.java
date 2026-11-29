package io.github.dwchambers91.goals;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class GoalService {

    private final Map<Long, Goal> goals = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public List<Goal> findAll() {
        return goals.values().stream()
                .sorted(Comparator.comparing(Goal::id))
                .toList();
    }

    public Optional<Goal> findById(long id) {
        return Optional.ofNullable(goals.get(id));
    }

    public Goal create(Goal goal) {
        Goal saved = goal.withId(nextId.getAndIncrement());
        goals.put(saved.id(), saved);
        return saved;
    }
}