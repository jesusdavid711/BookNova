/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.service;
import com.codeup.booknova.domain.Loan;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface for the Loan business logic services.
 * Handles stock management, penalty calculation, and delegates DAO operations.
 */
public interface ILoanService {

    /**
     * Registers a new loan transaction.
     * Includes business rules: max active loans per partner and book stock check.
     * Updates book stock (decrements available stock).
     * @param loan The loan object to register.
     * @throws SQLException If a database error occurs.
     * @throws IllegalArgumentException If business rules are violated (e.g., max loans reached, book unavailable).
     */
    void registerLoan(Loan loan) throws SQLException, IllegalArgumentException;

    /**
     * Processes a book return.
     * Calculates the penalty, updates the loan record (sets return_date), and increments book stock.
     * @param loanId The ID of the loan to return.
     * @return The calculated penalty amount (0.00 if on time).
     * @throws SQLException If a database error occurs.
     * @throws IllegalArgumentException If the loan is not found or already returned.
     */
    double returnLoan(int loanId) throws SQLException, IllegalArgumentException;
    
    /**
     * Retrieves a loan by its ID. Calculates current penalty if unreturned.
     */
    Loan findById(int loanId) throws SQLException;
    
    /**
     * Lists all unreturned loans, calculating the current penalty for each.
     */
    List<Loan> findUnreturnedLoans() throws SQLException;
    
    /**
     * Searches active loans by query (loan ID, book title, or partner ID number).
     */
    List<Loan> search(String query) throws SQLException;
}
