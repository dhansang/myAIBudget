package com.example.myaibudget;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import com.example.myaibudget.repository.TransactionRepository;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StatementApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
    }

    @Test
    void uploadAndListTransactions() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "statement.csv",
                "text/csv",
                "2026-06-28,Coffee,-5.99,Food\n2026-06-27,Train,-3.50,Transport".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/statements/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionsCreated").value(2));

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$[0].description").value("Coffee"))
                .andExpect(jsonPath("$[0].category").value("Food"));

        mockMvc.perform(get("/api/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpent").value(9.49))
                .andExpect(jsonPath("$.spendingByCategory.Food").value(5.99))
                .andExpect(jsonPath("$.spendingByCategory.Transport").value(3.5))
                .andExpect(jsonPath("$.monthlyTrend[0].month").value("2026-06"))
                .andExpect(jsonPath("$.monthlyTrend[0].totalSpent").value(9.49))
                .andExpect(jsonPath("$.unusualTransactions[0].description").value("Coffee"));
    }

    @Test
    void emptyUploadReturnsBadRequest() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.pdf",
                "application/pdf",
                new byte[0]
        );

        mockMvc.perform(multipart("/api/statements/upload").file(emptyFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    void malformedUploadReturnsBadRequest() throws Exception {
        MockMultipartFile invalidFile = new MockMultipartFile(
                "file",
                "statement.csv",
                "text/csv",
                "2026-06-28,Coffee,not-a-number,Food\n2026-06-27,Train,-3.50,Transport".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/statements/upload").file(invalidFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid transaction row at line 1"));
    }
}
