// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.service;

import com.expensetrackerapi.dto.request.TransactionRequest;
import com.expensetrackerapi.model.Transaction;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionService {

    Transaction addTransaction(String email, TransactionRequest request);

    List<Transaction> getAllTransactions(String email);

    Transaction getTransactionById(String email, Integer id);

    Transaction updateTransaction(String email, Integer id, TransactionRequest request);

    void deleteTransaction(String email, Integer id);

    List<Transaction> filterTransactions(String email, String category,
                                         LocalDateTime startDate, LocalDateTime endDate);
}
