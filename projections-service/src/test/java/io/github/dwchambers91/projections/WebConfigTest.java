package io.github.dwchambers91.projections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// cors check for the projections api
// angular posts json here so the browser will always preflight first
@WebMvcTest(ProjectionController.class)
class WebConfigTest {

    @Autowired
    private MockMvc mockMvc;

    // the controller needs a calculator bean to start even though these tests never reach it
    @MockitoBean
    private ProjectionCalculator calculator;

    // Access-Control-Request-Headers asks if the content-type header is ok
    // since posting json sends one
    @Test
    void approvesThePreflightForPostingJson() throws Exception {
        mockMvc.perform(options("/api/projections")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"))
                .andExpect(header().string("Access-Control-Allow-Methods", containsString("POST")));
    }

    @Test
    void rejectsOtherWebsites() throws Exception {
        mockMvc.perform(options("/api/projections")
                        .header("Origin", "http://evil.example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}