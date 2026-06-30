package com.example.myaibudget.controller;

import com.example.myaibudget.model.Transaction;
import com.example.myaibudget.model.TransactionResponse;
import com.example.myaibudget.service.AnalyticsService;
import com.example.myaibudget.service.StatementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class StatementController {

    private final StatementService statementService;
    private final AnalyticsService analyticsService;

    public StatementController(StatementService statementService, AnalyticsService analyticsService) {
        this.statementService = statementService;
        this.analyticsService = analyticsService;
    }

    @PostMapping("/statements/upload")
    public ResponseEntity<Map<String, Object>> uploadStatement(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "No file uploaded");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            int transactionsCreated = statementService.uploadStatement(file);
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Statement uploaded successfully");
            response.put("transactionsCreated", transactionsCreated);
            return ResponseEntity.ok(response);
        } catch (IOException ex) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions() {
        return ResponseEntity.ok(statementService.getTransactions().stream()
                .map(tx -> new TransactionResponse(
                        tx.getId(),
                        tx.getDate(),
                        tx.getDescription(),
                        tx.getAmount(),
                        tx.getMerchant(),
                        tx.getCategory(),
                        tx.getSource()))
                .toList());
    }

    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getAnalytics() {
        return ResponseEntity.ok(analyticsService.getAnalytics());
    }
}
