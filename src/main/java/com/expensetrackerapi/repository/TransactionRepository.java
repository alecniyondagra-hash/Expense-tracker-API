// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.repository;

import com.expensetrackerapi.model.Transaction;
import com.expensetrackerapi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    List<Transaction> findByUser(User user);

    List<Transaction> findByUserAndCategory(User user, String category);

    List<Transaction> findByUserAndDateBetween(User user, LocalDateTime start, LocalDateTime end);

    List<Transaction> findByUserAndCategoryAndDateBetween(
            User user, String category, LocalDateTime start, LocalDateTime end);

    // Monthly report: transactions for a user in a specific month/year
    @Query("SELECT t FROM Transaction t WHERE t.user = :user " +
           "AND MONTH(t.date) = :month AND YEAR(t.date) = :year")
    List<Transaction> findByUserAndMonth(
            @Param("user") User user,
            @Param("month") int month,
            @Param("year") int year);

    // Sum income
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user = :user AND t.type = 'income'")
    Double sumIncomeByUser(@Param("user") User user);

    // Sum expenses
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user = :user AND t.type = 'expense'")
    Double sumExpensesByUser(@Param("user") User user);

    // Admin: all transactions
    List<Transaction> findAll();
}
