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

@WebMvcTest(GoalController.class)
class GoalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GoalService goalService;

    private final Goal retireAt60 = new Goal(1L, "Retire at 60", 35,
            new BigDecimal("1200000"), 60,
            new BigDecimal("85000"), new BigDecimal("1500"));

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

    @Test
    void returnsOneGoalById() throws Exception {
        when(goalService.findById(1L)).thenReturn(Optional.of(retireAt60));

        mockMvc.perform(get("/api/goals/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Retire at 60"));
    }

    @Test
    void returns404WhenTheGoalDoesNotExist() throws Exception {
        when(goalService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/goals/99"))
                .andExpect(status().isNotFound());
    }
}