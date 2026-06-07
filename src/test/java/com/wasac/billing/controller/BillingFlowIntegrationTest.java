package com.wasac.billing.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wasac.billing.dto.AuthRequest;
import com.wasac.billing.dto.CreatePaymentRequest;
import com.wasac.billing.dto.GenerateBillRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BillingFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void operatorGeneratesBillFinanceApprovesAndRecordsPayment() throws Exception {
        String operatorToken = loginToken("operator@wasac.rw", "operator123");
        String financeToken = loginToken("finance@wasac.rw", "finance123");

        Long meterId = findFirstMeterId(operatorToken);
        int month = LocalDate.now().getMonthValue();
        int year = LocalDate.now().getYear();

        GenerateBillRequest generateRequest = new GenerateBillRequest(meterId, month, year, 15);
        String billResponse = mockMvc.perform(post("/api/v1/bills/generate")
                        .header("Authorization", "Bearer " + operatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(generateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.approvalStatus").value("PENDING_APPROVAL"))
                .andReturn().getResponse().getContentAsString();

        Long billId = objectMapper.readTree(billResponse).path("data").path("id").asLong();
        BigDecimal total = new BigDecimal(
                objectMapper.readTree(billResponse).path("data").path("totalAmount").asText());

        mockMvc.perform(post("/api/v1/bills/" + billId + "/payments")
                        .header("Authorization", "Bearer " + operatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreatePaymentRequest(total, "MOBILE_MONEY", "REF-should-fail"))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/bills/" + billId + "/approve")
                        .header("Authorization", "Bearer " + financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvalStatus").value("APPROVED"));

        BigDecimal partial = total.divide(BigDecimal.valueOf(2), 2, java.math.RoundingMode.HALF_UP);
        Long paymentId = recordPayment(operatorToken, billId, partial);

        mockMvc.perform(get("/api/v1/bills/" + billId)
                        .header("Authorization", "Bearer " + operatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.amountPaid").value(0));

        mockMvc.perform(post("/api/v1/payments/" + paymentId + "/approve")
                        .header("Authorization", "Bearer " + financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvalStatus").value("APPROVED"));

        mockMvc.perform(get("/api/v1/bills/" + billId)
                        .header("Authorization", "Bearer " + operatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PARTIAL"));

        BigDecimal remainder = total.subtract(partial);
        Long finalPaymentId = recordPayment(operatorToken, billId, remainder);

        mockMvc.perform(post("/api/v1/payments/" + finalPaymentId + "/approve")
                        .header("Authorization", "Bearer " + financeToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/bills/" + billId)
                        .header("Authorization", "Bearer " + operatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"))
                .andExpect(jsonPath("$.data.outstandingBalance").value(0));
    }

    @Test
    void customerCanViewOwnBills() throws Exception {
        String customerToken = loginToken("customer@wasac.rw", "customer123");

        mockMvc.perform(get("/api/v1/customers/me")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/v1/bills/me")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    private Long recordPayment(String token, Long billId, BigDecimal amount) throws Exception {
        CreatePaymentRequest payment = new CreatePaymentRequest(amount, "MOBILE_MONEY", "REF-" + System.nanoTime());
        String response = mockMvc.perform(post("/api/v1/bills/" + billId + "/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.approvalStatus").value("PENDING_APPROVAL"))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).path("data").path("id").asLong();
    }

    private Long findFirstMeterId(String token) throws Exception {
        String response = mockMvc.perform(get("/api/v1/meters")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode meters = objectMapper.readTree(response).path("data");
        return meters.get(0).path("id").asLong();
    }

    private String loginToken(String email, String password) throws Exception {
        AuthRequest request = new AuthRequest(email, password);
        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).path("data").path("token").asText();
    }
}
