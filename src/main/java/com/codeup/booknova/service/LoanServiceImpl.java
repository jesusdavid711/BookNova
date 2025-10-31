/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.service;

import com.codeup.booknova.dao.IBookDAO;
import com.codeup.booknova.dao.ILoanDAO;
import com.codeup.booknova.dao.BookDAOImpl;
import com.codeup.booknova.dao.LoanDAOImpl;
import com.codeup.booknova.domain.Book;
import com.codeup.booknova.domain.Loan;
import com.codeup.booknova.util.LoggerManager;
import java.sql.SQLException;
import java.util.List;
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;

/**
 * Implementation of ILoanService.
 * Contains business logic for Loan transactions, stock management, and penalties.
 */
public class LoanServiceImpl implements ILoanService {
    
    private final ILoanDAO loanDAO = new LoanDAOImpl();
    private final IBookDAO bookDAO = new BookDAOImpl(); // Usamos IBookDAO para manipular el stock directamente
    
    // Business Rule: Maximum allowed active loans per partner
    private static final int MAX_ACTIVE_LOANS = 3; 
    // Business Rule: Penalty amount per overdue day
    private static final double PENALTY_PER_DAY = 1.00; 

    // --------------------------------------------------------------------------
    // UTILITY: Calculates the penalty amount based on the due date
    // --------------------------------------------------------------------------
    private double calculatePenalty(Loan loan) {
        // Asume que loan.getDueDate() retorna un LocalDateTime que se convierte a LocalDate
        LocalDate dueDate = loan.getDueDate().toLocalDate(); 
        LocalDate today = LocalDate.now();
        
        if (today.isAfter(dueDate)) {
            // Calculate days overdue
            long daysOverdue = ChronoUnit.DAYS.between(dueDate, today);
            return daysOverdue * PENALTY_PER_DAY;
        }
        return 0.00;
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: registerLoan (Borrowing a Book)
    // --------------------------------------------------------------------------
    @Override
    public void registerLoan(Loan loan) throws SQLException, IllegalArgumentException {
        // 1. Validation: Check if the partner has too many active loans
        List<Loan> activeLoans = loanDAO.findActiveLoansByPartnerId(loan.getPartnerId());
        if (activeLoans.size() >= MAX_ACTIVE_LOANS) {
            throw new IllegalArgumentException("Partner ID " + loan.getPartnerId() + " has reached the maximum limit of " + MAX_ACTIVE_LOANS + " active loans.");
        }

        // 2. Validation: Check book availability
        Book book = bookDAO.findById(loan.getBookId());
        if (book == null || book.getAvailableStock() <= 0) {
            throw new IllegalArgumentException("Book ID " + loan.getBookId() + " is not available for loan (Stock: " + (book != null ? book.getAvailableStock() : 0) + ").");
        }

        // 3. Delegation: Create the loan record
        loanDAO.create(loan);
        
        // 4. Business Logic: Update Book Stock
        // CORRECCIÓN: Usar la firma correcta del DAO: updateAvailableStock(bookId, delta)
        bookDAO.updateAvailableStock(loan.getBookId(), -1); 
        
        LoggerManager.logInfo("Service: Loan registered successfully. Book stock updated.");
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: returnLoan (Returning a Book)
    // --------------------------------------------------------------------------
    @Override
    public double returnLoan(int loanId) throws SQLException, IllegalArgumentException {
        // 1. Fetch Loan
        Loan loan = loanDAO.findById(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("Loan ID " + loanId + " not found.");
        }
        if (loan.isReturned()) {
            throw new IllegalArgumentException("Loan ID " + loanId + " was already returned.");
        }

        // 2. Business Logic: Calculate Penalty
        double penalty = calculatePenalty(loan);
        loan.setPenaltyAmount(penalty);

        // 3. Delegation: Update Loan Record (sets return_date = CURDATE())
        loanDAO.update(loan);

        // 4. Business Logic: Update Book Stock
        Book book = bookDAO.findById(loan.getBookId());
        if (book != null) {
            // CORRECCIÓN: Usar la firma correcta del DAO: updateAvailableStock(bookId, delta)
            bookDAO.updateAvailableStock(loan.getBookId(), 1); 
        } else {
            LoggerManager.logWarning("Book ID " + loan.getBookId() + " associated with loan not found during return process.");
        }
        
        LoggerManager.logInfo("Service: Loan returned successfully. Penalty: " + penalty);
        return penalty;
    }
    
    // --- Standard Search/List Methods ---

    @Override
    public List<Loan> findUnreturnedLoans() throws SQLException {
        // This is where you might pre-calculate and set the current penalty for display purposes
        List<Loan> loans = loanDAO.findUnreturnedLoans();
        loans.forEach(loan -> loan.setPenaltyAmount(calculatePenalty(loan)));
        return loans;
    }
    
    @Override
    public Loan findById(int loanId) throws SQLException {
        Loan loan = loanDAO.findById(loanId);
        if (loan != null && !loan.isReturned()) {
             loan.setPenaltyAmount(calculatePenalty(loan));
        }
        return loan;
    }

    @Override
    public List<Loan> search(String query) throws SQLException {
        List<Loan> loans = loanDAO.search(query);
        loans.forEach(loan -> loan.setPenaltyAmount(calculatePenalty(loan)));
        return loans;
    }
}
