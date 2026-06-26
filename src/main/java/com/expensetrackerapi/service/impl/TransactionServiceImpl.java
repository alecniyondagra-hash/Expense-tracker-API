// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.service.impl;

import com.expensetrackerapi.dto.request.BudgetRequest;
import com.expensetrackerapi.dto.request.TransactionRequest;
import com.expensetrackerapi.exception.BadRequestException;
import com.expensetrackerapi.exception.ResourceNotFoundException;
import com.expensetrackerapi.model.Transaction;
import com.expensetrackerapi.model.User;
import com.expensetrackerapi.repository.TransactionRepository;
import com.expensetrackerapi.repository.UserRepository;
import com.expensetrackerapi.service.EmailService;
import com.expensetrackerapi.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Override
    public Transaction addTransaction(String email, TransactionRequest request) {
        User user = getUser(email);

        // Validate type
        if (!request.getType().equalsIgnoreCase("income") &&
                !request.getType().equalsIgnoreCase("expense")) {
            throw new BadRequestException("Type must be 'income' or 'expense'");
        }

        Transaction transaction = Transaction.builder()
                .user(user)
                .type(request.getType().toLowerCase())
                .category(request.getCategory())
                .amount(request.getAmount())
                .date(request.getDate() != null ? request.getDate() : LocalDateTime.now())
                .description(request.getDescription())
                .build();

        Transaction saved = transactionRepository.save(transaction);

        // Check budget alert after adding expense
        if (transaction.getType().equals("expense") && user.getBudgetLimit() != null) {
            Double totalExpenses = transactionRepository.sumExpensesByUser(user);
            if (totalExpenses > user.getBudgetLimit()) {
                emailService.sendBudgetAlert(user.getEmail(), totalExpenses, user.getBudgetLimit());
            }
        }

        return saved;
    }

    @Override
    public List<Transaction> getAllTransactions(String email) {
        User user = getUser(email);
        return transactionRepository.findByUser(user);
    }

    @Override
    public Transaction getTransactionById(String email, Integer id) {
        User user = getUser(email);
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        // Make sure the transaction belongs to the requesting user
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied");
        }

        return transaction;
    }

    @Override
    public Transaction updateTransaction(String email, Integer id, TransactionRequest request) {
        Transaction transaction = getTransactionById(email, id);

        if (request.getType() != null) {
            if (!request.getType().equalsIgnoreCase("income") &&
                    !request.getType().equalsIgnoreCase("expense")) {
                throw new BadRequestException("Type must be 'income' or 'expense'");
            }
            transaction.setType(request.getType().toLowerCase());
        }
        if (request.getCategory() != null) transaction.setCategory(request.getCategory());
        if (request.getAmount() != null) transaction.setAmount(request.getAmount());
        if (request.getDate() != null) transaction.setDate(request.getDate());
        if (request.getDescription() != null) transaction.setDescription(request.getDescription());

        return transactionRepository.save(transaction);
    }

    @Override
    public void deleteTransaction(String email, Integer id) {
        Transaction transaction = getTransactionById(email, id);
        transactionRepository.delete(transaction);
    }

    @Override
    public List<Transaction> filterTransactions(String email, String category,
                                                 LocalDateTime startDate, LocalDateTime endDate) {
        User user = getUser(email);

        if (category != null && startDate != null && endDate != null) {
            return transactionRepository.findByUserAndCategoryAndDateBetween(user, category, startDate, endDate);
        } else if (category != null) {
            return transactionRepository.findByUserAndCategory(user, category);
        } else if (startDate != null && endDate != null) {
            return transactionRepository.findByUserAndDateBetween(user, startDate, endDate);
        } else {
            return transactionRepository.findByUser(user);
        }
    }

    // Helper to get user by email
    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
