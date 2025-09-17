package com.carepay.interviewtest2025;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InterviewTest2025ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getClaim_shouldReturnSampleClaim_itemsAnyOrder() throws Exception {
        mockMvc.perform(get("/api/claims/{id}", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.policyNumber").value("POL-123"))
                .andExpect(jsonPath("$.claimantName").value("Onyango Dickens"))
                .andExpect(jsonPath("$.status").value("OPEN"))

                .andExpect(jsonPath("$.items[?(@.description == 'General consultation')].amount").value(50.00))
                .andExpect(jsonPath("$.items[?(@.description == 'General consultation')].status").value("PENDING"))
                .andExpect(jsonPath("$.items[?(@.description == 'Blood test')].amount").value(30.00))
                .andExpect(jsonPath("$.items[?(@.description == 'Blood test')].status").value("APPROVED"))
                .andExpect(jsonPath("$.items[?(@.description == 'X-ray imaging')].amount").value(100.00))
                .andExpect(jsonPath("$.items[?(@.description == 'X-ray imaging')].status").value("PENDING"));
    }


    @Test
    void contextLoads() {
    }

}
