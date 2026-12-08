package io.github.dwchambers91.projections;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// web layer for the projections service
// all the math lives in ProjectionCalculator this class just handles http
@RestController
@RequestMapping("/api/projections")
public class ProjectionController {

    private final ProjectionCalculator calculator;

    // constructor injection spring passes in the ProjectionCalculator bean
    public ProjectionController(ProjectionCalculator calculator) {
        this.calculator = calculator;
    }

    // POST /api/projections with the goal numbers as json
    // Valid checks the ProjectionRequest rules first bad input gets a 400 and never reaches the math
    // returning the record directly means 200 OK nothing gets created so its not a 201
    // uses the default 5% return same assumption the angular dashboard shows in its disclaimer
    @PostMapping
    public Projection project(@Valid @RequestBody ProjectionRequest request) {
        return calculator.project(request);
    }
}