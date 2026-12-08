package io.github.dwchambers91.projections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// web slice only the controller and the exception handler get loaded
// the calculator is mocked since its math is already covered by ProjectionCalculatorTest
// these tests check http json validation and status codes
@WebMvcTest(ProjectionController.class)
class ProjectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectionCalculator calculator;

    private static final String VALID_JSON = """
        {"currentAge": 35, "targetAmount": 1200000, "targetAge": 60,
         "currentSavings": 85000, "monthlyContribution": 1500}
        """;

    // 200 not 201 since nothing gets created
    // checks the record fields come out as json with the right names
    @Test
    void returnsProjectionAs200() throws Exception {
        when(calculator.project(any(ProjectionRequest.class))).thenReturn(new Projection(
                new BigDecimal("1189174.25"), false, new BigDecimal("1518.18"), new BigDecimal("18.18")));

        mockMvc.perform(post("/api/projections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectedBalance").value(1189174.25))
                .andExpect(jsonPath("$.onTrack").value(false))
                .andExpect(jsonPath("$.extraMonthlyNeeded").value(18.18));
    }

    // no time left the nulls should come through as json null
    // angular expects number | null for these two
    @Test
    void sendsNullsWhenThereIsNoTimeLeft() throws Exception {
        when(calculator.project(any(ProjectionRequest.class))).thenReturn(new Projection(
                new BigDecimal("85000.00"), false, null, null));

        mockMvc.perform(post("/api/projections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requiredMonthlyContribution").value(nullValue()))
                .andExpect(jsonPath("$.extraMonthlyNeeded").value(nullValue()));
    }

    // target age 30 before current age 35 breaks the AssertTrue rule
    // the error key is the method name without "is"
    @Test
    void rejectsTargetAgeBeforeCurrentAge() throws Exception {
        String json = VALID_JSON.replace("\"targetAge\": 60", "\"targetAge\": 30");

        mockMvc.perform(post("/api/projections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.targetAgeNotBeforeCurrentAge")
                        .value("targetAge must not be before currentAge"));

        verifyNoInteractions(calculator);
    }

    // empty object so all 5 fields fail NotNull
    // the AssertTrue method returns true for nulls so it doesnt add a 6th error
    @Test
    void reportsEveryMissingField() throws Exception {
        mockMvc.perform(post("/api/projections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid projection request"))
                .andExpect(jsonPath("$.errors.length()").value(5));

        verifyNoInteractions(calculator);
    }
}