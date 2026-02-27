package com.carepay.interviewtest2025;

import com.carepay.interviewtest2025.dto.ClaimItemCreateRequest;
import com.carepay.interviewtest2025.model.ClaimItemStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ClaimIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetSampleClaim() throws Exception {
        mockMvc.perform(get("/api/claims/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyNumber").value("POL-999"))
                .andExpect(jsonPath("$.claimantName").value("John Doe"))
                .andExpect(jsonPath("$.items.length()").isNotEmpty());
    }

    @Test
    void testAddItemToClaim() throws Exception {
        // First get current count
        String responseContent = mockMvc.perform(get("/api/claims/1"))
                .andReturn().getResponse().getContentAsString();
        int initialCount = com.jayway.jsonpath.JsonPath.read(responseContent, "$.items.length()");

        ClaimItemCreateRequest request = new ClaimItemCreateRequest("Back cover", new BigDecimal("25.00"), ClaimItemStatus.PENDING);

        mockMvc.perform(post("/api/claims/1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("Back cover"))
                .andExpect(jsonPath("$.amount").value(25.00))
                .andExpect(jsonPath("$.status").value("PENDING"));

        // Verify count increased by 1
        mockMvc.perform(get("/api/claims/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(initialCount + 1));
    }
}
