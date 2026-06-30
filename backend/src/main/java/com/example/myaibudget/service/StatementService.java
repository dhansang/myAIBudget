package com.example.myaibudget.service;

import com.example.myaibudget.model.Transaction;
import com.example.myaibudget.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class StatementService {

    private final TransactionRepository transactionRepository;

    public StatementService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public int uploadStatement(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("No file uploaded");
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!originalName.endsWith(".csv") && !originalName.endsWith(".txt")) {
            throw new IOException("Unsupported file type. Please upload a .csv or .txt file");
        }

        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        List<Transaction> transactions = parseTransactions(content);

        if (transactions.isEmpty()) {
            throw new IOException("No transactions could be parsed from the uploaded statement");
        }

        transactionRepository.saveAll(transactions);
        return transactions.size();
    }

    private List<Transaction> parseTransactions(String content) throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return transactions;
        }

        String[] lines = content.split("\\R+");
        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            String[] parts = trimmed.split(",");
            if (parts.length < 4) {
                throw new IOException("Invalid transaction row at line " + lineNumber);
            }

            String date = parts[0].trim();
            String description = parts[1].trim();
            String amountValue = parts[2].trim();
            String category = parts[3].trim();

            try {
                double amount = Double.parseDouble(amountValue);
                if (date.isBlank() || description.isBlank() || category.isBlank()) {
                    throw new IOException("Invalid transaction row at line " + lineNumber);
                }
                transactions.add(new Transaction(
                        date,
                        description,
                        amount,
                        description,
                        category,
                        "upload"
                ));
            } catch (NumberFormatException e) {
                throw new IOException("Invalid transaction row at line " + lineNumber);
            }
        }

        return transactions;
    }

    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }
}
