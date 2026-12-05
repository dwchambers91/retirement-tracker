package io.github.dwchambers91.goals;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// web layer turns http requests into service calls and the results back into json
// RestController means every return value gets written as json (jackson does it)
@RestController
// every url in this class starts with /api/goals
@RequestMapping("/api/goals")
public class GoalController {

    private final GoalService goalService;

    // constructor injection no @Autowired needed when theres only one constructor
    // final field so it cant change and its easy to pass a mock in tests
    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    // GET /api/goals returns the whole list with 200
    @GetMapping
    public List<Goal> findAll() {
        return goalService.findAll();
    }

    // GET /api/goals/1 the {id} part of the url comes in through PathVariable
    // 200 with the goal if its there 404 if the optional is empty
    @GetMapping("/{id}")
    public ResponseEntity<Goal> findById(@PathVariable long id) {
        return goalService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/goals creates a goal
    // RequestBody has jackson turn the json into a GoalRequest
    // Valid runs the GoalRequest rules before this method body runs
    // if any rule fails spring throws MethodArgumentNotValidException and sends a 400
    // so the service never gets bad data
    @PostMapping
    public ResponseEntity<Goal> create(@Valid @RequestBody GoalRequest request) {
        Goal created = goalService.create(request);
        // builds the url of the new goal from the current request url plus the new id
        // like http://localhost:8081/api/goals/1 so it works on any host or port
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        // 201 Created with a Location header and the new goal in the body is the rest convention
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/goals/1 replaces the whole goal (put means send every field)
    // same Valid rules as POST since its the same GoalRequest
    // 200 with the updated goal or 404 if that id doesnt exist
    @PutMapping("/{id}")
    public ResponseEntity<Goal> update(@PathVariable long id, @Valid @RequestBody GoalRequest request) {
        return goalService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/goals/1
    // 204 No Content means it worked and there is no body to send back
    // ResponseEntity<Void> because there is never a body
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        return goalService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
