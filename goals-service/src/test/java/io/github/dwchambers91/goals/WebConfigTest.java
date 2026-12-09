package io.github.dwchambers91.goals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// checks the cors rules by pretending to be a browser
// browsers send an Origin header saying which website the request came from
// WebMvcTest loads WebMvcConfigurer classes like WebConfig along with the controller
@WebMvcTest(GoalController.class)
class WebConfigTest {

    private static final String ANGULAR_ORIGIN = "http://localhost:4200";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GoalService goalService;

    // the header my browser said was missing
    // now it should come back naming the angular origin
    @Test
    void letsTheAngularAppReadResponses() throws Exception {
        when(goalService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/goals").header("Origin", ANGULAR_ORIGIN))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", ANGULAR_ORIGIN));
    }

    // fake preflight the OPTIONS request a browser sends before a PUT
    // Access-Control-Request-Method asks "can i send a PUT"
    // spring answers it without ever calling the controller
    @Test
    void approvesThePreflightForPut() throws Exception {
        mockMvc.perform(options("/api/goals/1")
                        .header("Origin", ANGULAR_ORIGIN)
                        .header("Access-Control-Request-Method", "PUT"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Methods", containsString("PUT")));
    }

    // any other website gets turned away
    // spring sends 403 for an origin thats not on the list
    @Test
    void rejectsOtherWebsites() throws Exception {
        mockMvc.perform(get("/api/goals").header("Origin", "http://evil.example.com"))
                .andExpect(status().isForbidden());
    }
}