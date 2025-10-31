/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.dao;

import com.codeup.booknova.domain.Loan;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface for Loan Data Access Object (DAO).
 */
public interface ILoanDAO {
    
    // Loan Operations
    void create(Loan loan) throws SQLException;
    
    // Update is primarily used for setting the return date
    void update(Loan loan) throws SQLException; 
    
    Loan findById(int loanId) throws SQLException;
    
    // Find active loans for a specific partner (Business Logic)
    List<Loan> findActiveLoansByPartnerId(int partnerId) throws SQLException;
    
    // Find all unreturned loans (for main listing/overdue checks)
    List<Loan> findUnreturnedLoans() throws SQLException;
    
    // Search by loan ID, book title/ISBN, or partner ID number
    List<Loan> search(String query) throws SQLException;
}
