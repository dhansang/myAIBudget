package com.example.myaibudget.service;

import com.example.myaibudget.model.Transaction;
import com.example.myaibudget.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final TransactionRepository transactionRepository;

    public AnalyticsService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Map<String, Object> getAnalytics() {
        List<Transaction> transactions = transactionRepository.findAll();

        double totalSpent = transactions.stream()
                .mapToDouble(tx -> Math.abs(tx.getAmount() == null ? 0 : tx.getAmount()))
                .sum();

        Map<String, Double> spendingByCategory = new LinkedHashMap<>();
        for (Transaction tx : transactions) {
            String category = tx.getCategory() == null ? "Uncategorized" : tx.getCategory();
            spendingByCategory.merge(category, Math.abs(tx.getAmount() == null ? 0 : tx.getAmount()), Double::sum);
        }

        Map<String, Double> monthlyTotals = new LinkedHashMap<>();
        for (Transaction tx : transactions) {
            if (tx.getDate() == null || tx.getAmount() == null) {
                continue;
            }

            String month = parseMonth(tx.getDate());
            if (month == null) {
                continue;
            }
            monthlyTotals.merge(month, Math.abs(tx.getAmount()), Double::sum);
        }

        List<Map<String, Object>> monthlyTrend = new ArrayList<>();
        for (Map.Entry<String, Double> entry : monthlyTotals.entrySet()) {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("month", entry.getKey());
            point.put("totalSpent", entry.getValue());
            monthlyTrend.add(point);
        }

        List<Map<String, Object>> unusualTransactions = new ArrayList<>();
        for (Transaction tx : transactions) {
            if (tx.getAmount() == null || tx.getAmount() >= -5.0) {
                continue;
            }
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("description", tx.getDescription());
            detail.put("amount", tx.getAmount());
            detail.put("category", tx.getCategory());
            unusualTransactions.add(detail);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("totalSpent", totalSpent);
        response.put("spendingByCategory", spendingByCategory);
        response.put("monthlyTrend", monthlyTrend);
        response.put("unusualTransactions", unusualTransactions);
        return response;
    }

    private String parseMonth(String dateValue) {
        if (dateValue == null || dateValue.isBlank()) {
            return null;
        }

        try {
            return YearMonth.parse(dateValue, DateTimeFormatter.ISO_LOCAL_DATE).toString();
        } catch (Exception ignored) {
            return null;
        }
    }
}
