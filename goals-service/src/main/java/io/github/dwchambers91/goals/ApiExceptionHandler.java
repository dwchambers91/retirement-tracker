package io.github.dwchambers91.goals;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

// one place that turns exceptions from any controller into http error responses
// RestControllerAdvice means spring applies it to every RestController automatically
// GoalController try catch wont need try/catch
@RestControllerAdvice
public class ApiExceptionHandler {

    // runs whenever a @Valid check fails
    // spring throws MethodArgumentNotValidException before the controller method starts
    // returning a ProblemDetail makes spring send a rfc 9457 error json
    // with content type application/problem+json
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex) {
        // getFieldErrors has one entry per broken rule
        // field is the json field name and default message is like "must not be null"
        // the AssertTrue method shows up as field targetAgeAfterCurrentAge
        // the getter name without "is"
        // if one field breaks two rules the merge function joins the messages with a semicolon
        // TreeMap keeps the fields sorted by name so the output is the same every time
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        // allows multiple errors with the same key
                        (first, second) -> first + "; " + second,
                        TreeMap::new));

        // forStatusAndDetail fills in status and detail
        // title is a short summary and errors is custom allowed by spec
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "One or more fields are invalid");
        problem.setTitle("Invalid goal");
        problem.setProperty("errors", errors);
        return problem;
    }
}