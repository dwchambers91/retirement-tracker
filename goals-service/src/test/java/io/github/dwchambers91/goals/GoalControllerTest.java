package io.github.dwchambers91.goals;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import org.springframework.http.MediaType;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

// slice test that only starts the web layer for GoalController
// no service no repository no database so its fast
// the jsonPath and status imports have to come from MockMvcResultMatchers (test.web.servlet) not the rest client ones
@WebMvcTest(GoalController.class)
class GoalControllerTest {

    // fake http client that calls the controller without starting a real server
    @Autowired
    private MockMvc mockMvc;

    // replaces the real GoalService with a mockito mock
    // i decide what it returns with when(...) so this only tests the controller
    @MockitoBean
    private GoalService goalService;

    // sample goal the mock hands back
    private final Goal retireAt60 = new Goal(1L, "Retire at 60", 35,
            new BigDecimal("1200000"), 60,
            new BigDecimal("85000"), new BigDecimal("1500"));

    // GET list returns 200 and the json has the goal in it
    // $ is the root of the json and $[0] is the first item in the array
    @Test
    void listsAllGoals() throws Exception {
        when(goalService.findAll()).thenReturn(List.of(retireAt60));

        mockMvc.perform(get("/api/goals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Retire at 60"))
                .andExpect(jsonPath("$[0].targetAmount").value(1200000));
    }

    // GET one that exists gives 200
    @Test
    void returnsOneGoalById() throws Exception {
        when(goalService.findById(1L)).thenReturn(Optional.of(retireAt60));

        mockMvc.perform(get("/api/goals/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Retire at 60"));
    }

    // GET one that doesnt exist the mock returns an empty optional so the controller should give 404
    @Test
    void returns404WhenTheGoalDoesNotExist() throws Exception {
        when(goalService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/goals/99"))
                .andExpect(status().isNotFound());
    }

    // valid request body as a java text block so i can see the exact json going over the wire
    // the bad input tests copy it and replace one piece
    private static final String VALID_JSON = """
        {"name": "Retire at 60", "currentAge": 35, "targetAmount": 1200000,
         "targetAge": 60, "currentSavings": 85000, "monthlyContribution": 1500}
        """;

    // happy path POST should give 201 a Location header pointing at the new goal and the goal in the body
    // any(GoalRequest.class) means return retireAt60 no matter what request comes in
    @Test
    void createsGoalAndReturns201WithLocation() throws Exception {
        when(goalService.create(any(GoalRequest.class))).thenReturn(retireAt60);

        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/goals/1")))
                .andExpect(jsonPath("$.id").value(1));
    }

    // only spaces for the name should fail NotBlank and give 400
    // now also checks the problem detail body says which field and why
    @Test
    void rejectsBlankName() throws Exception {
        String json = VALID_JSON.replace("\"Retire at 60\"", "\"   \"");

        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Invalid goal"))
                .andExpect(jsonPath("$.errors.name").value("must not be blank"));

        // proves the bad data never even reached the service not just that we got a 400
        verifyNoInteractions(goalService);
    }

    // target age 30 is less than current age 35 so the AssertTrue rule fails
    // the error key is the method name without "is" and the message is written in GoalRequest
    @Test
    void rejectsTargetAgeNotAfterCurrentAge() throws Exception {
        String json = VALID_JSON.replace("\"targetAge\": 60", "\"targetAge\": 30");

        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.targetAgeAfterCurrentAge")
                        .value("targetAge must be greater than currentAge"));

        verifyNoInteractions(goalService);
    }

    // only a blank name so the other 5 fields are missing
    // every broken rule should show up not just the first one
    // that way the user can fix everything in one try
    @Test
    void reportsEveryInvalidField() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(6))
                .andExpect(jsonPath("$.errors.currentAge").value("must not be null"))
                .andExpect(jsonPath("$.errors.monthlyContribution").value("must not be null"));

        verifyNoInteractions(goalService);
    }

    // eq(1L) means the id has to be exactly 1 and any() means any request body
    // when you use a matcher for one argument mockito makes you use matchers for all of them
    @Test
    void updatesGoalAndReturns200() throws Exception {
        when(goalService.update(eq(1L), any(GoalRequest.class))).thenReturn(Optional.of(retireAt60));

        mockMvc.perform(put("/api/goals/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Retire at 60"));
    }

    @Test
    void updateReturns404WhenTheGoalDoesNotExist() throws Exception {
        when(goalService.update(eq(99L), any(GoalRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/goals/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isNotFound());
    }

    // put uses the same validation as post so bad data is a 400 and never reaches the service
    @Test
    void updateRejectsInvalidGoal() throws Exception {
        String json = VALID_JSON.replace("\"currentAge\": 35", "\"currentAge\": 10");

        mockMvc.perform(put("/api/goals/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(goalService);
    }

    @Test
    void deletesGoalAndReturns204() throws Exception {
        when(goalService.delete(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/goals/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteReturns404WhenTheGoalDoesNotExist() throws Exception {
        when(goalService.delete(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/goals/99"))
                .andExpect(status().isNotFound());
    }
}
