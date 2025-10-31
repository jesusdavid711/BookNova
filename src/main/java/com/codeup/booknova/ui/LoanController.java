/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.ui;
import com.codeup.booknova.domain.Loan;
import com.codeup.booknova.service.ILoanService;
import com.codeup.booknova.service.LoanServiceImpl;
import com.codeup.booknova.util.LoggerManager;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controller class to handle the Loan Management Module UI (via JOptionPane).
 */
public class LoanController {

    private final ILoanService loanService = new LoanServiceImpl();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // --------------------------------------------------------------------------
    // Displays the loan management menu and directs the action
    // --------------------------------------------------------------------------
    public void showLoanMenu() {
        String[] options = {"New Loan", "Return Book", "List Active Loans", "Return to Main Menu"};
        int choice;

        do {
            choice = JOptionPane.showOptionDialog(
                null,
                "Loan Management. Select an option:",
                "Loan Module",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            try {
                switch (choice) {
                    case 0:
                        showCreateLoanDialog();
                        break;
                    case 1:
                        showReturnBookDialog();
                        break;
                    case 2:
                        showListActiveLoansDialog();
                        break;
                    case 3: // Return to Main Menu
                    case JOptionPane.CLOSED_OPTION:
                        return;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Database Error: Check console/log.", "Error", JOptionPane.ERROR_MESSAGE);
                LoggerManager.logSevere("DB Error in LoanController", e);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Validation/Business Rule Error", JOptionPane.WARNING_MESSAGE);
                LoggerManager.logWarning("Business Rule Violated: " + e.getMessage());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "An unexpected error occurred: " + e.getMessage(), "General Error", JOptionPane.ERROR_MESSAGE);
                LoggerManager.logSevere("Unexpected error in LoanController", e);
            }
        } while (true);
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Dialog for creating a new loan
    // --------------------------------------------------------------------------
    private void showCreateLoanDialog() throws SQLException {
        // 1. Get required IDs
        String partnerIdStr = JOptionPane.showInputDialog("Enter Partner ID:");
        if (partnerIdStr == null || partnerIdStr.trim().isEmpty()) return;

        String bookIdStr = JOptionPane.showInputDialog("Enter Book ID:");
        if (bookIdStr == null || bookIdStr.trim().isEmpty()) return;
        
        // 2. Get due date (simple 7-day rule, can be configured)
        LocalDateTime dueDate = LocalDateTime.now().plusDays(7);
        String formattedDueDate = dueDate.format(DATE_FORMAT);

        // 3. Execution
        try {
            int partnerId = Integer.parseInt(partnerIdStr.trim());
            int bookId = Integer.parseInt(bookIdStr.trim());
            
            Loan newLoan = new Loan();
            newLoan.setPartnerId(partnerId);
            newLoan.setBookId(bookId);
            newLoan.setDueDate(dueDate);
            
            loanService.registerLoan(newLoan);

            JOptionPane.showMessageDialog(null, 
                String.format("Loan registered successfully. ID: %d. Due Date: %s", newLoan.getLoanId(), formattedDueDate), 
                "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error: Partner ID and Book ID must be valid integers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Dialog for returning a book
    // --------------------------------------------------------------------------
    private void showReturnBookDialog() throws SQLException {
        String loanIdStr = JOptionPane.showInputDialog("Enter Loan ID for return:");
        if (loanIdStr == null || loanIdStr.trim().isEmpty()) return;

        try {
            int loanId = Integer.parseInt(loanIdStr.trim());
            
            // 1. Check current status and calculate penalty
            Loan loan = loanService.findById(loanId);
            if (loan == null || loan.isReturned()) {
                 JOptionPane.showMessageDialog(null, "Loan ID " + loanId + " not found or already returned.", "Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            
            // 2. Process return and get final penalty
            double penalty = loanService.returnLoan(loanId);
            
            String message = "Book returned successfully. ";
            if (penalty > 0.0) {
                message += String.format("ATTENTION: Overdue penalty is $%.2f.", penalty);
                JOptionPane.showMessageDialog(null, message, "Success with Penalty", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, message, "Success", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error: Loan ID must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Dialog for listing active (unreturned) loans
    // --------------------------------------------------------------------------
    private void showListActiveLoansDialog() throws SQLException {
        String query = JOptionPane.showInputDialog(null,
                "Enter Loan ID, Book Title, or Partner ID Number to search (Leave empty to list all unreturned loans):",
                "Search Active Loans",
                JOptionPane.PLAIN_MESSAGE);

        if (query == null) return; // User canceled

        List<Loan> loans = loanService.search(query.trim());

        if (loans.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No unreturned loans found matching the search criteria.", "Result", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Build the result table
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s | %-10s | %-10s | %-12s | %-12s | %-8s\n",
                "ID", "BOOK ID", "PARTNER ID", "LOAN DATE", "DUE DATE", "PENALTY"));
        sb.append("--------------------------------------------------------------------------------\n");

        for (Loan loan : loans) {
            // Check for overdue status
            String penaltyDisplay = loan.getPenaltyAmount() > 0 ? String.format("$%.2f*", loan.getPenaltyAmount()) : "$0.00";
            
            sb.append(String.format("%-5d | %-10d | %-10d | %-12s | %-12s | %-8s\n",
                    loan.getLoanId(),
                    loan.getBookId(),
                    loan.getPartnerId(),
                    loan.getLoanDate().format(DATE_FORMAT),
                    loan.getDueDate().format(DATE_FORMAT),
                    penaltyDisplay
            ));
        }

        JOptionPane.showMessageDialog(null, sb.toString(), "Active Loans (" + loans.size() + " found)", JOptionPane.PLAIN_MESSAGE);
    }
}
