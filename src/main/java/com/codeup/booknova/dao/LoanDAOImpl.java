/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.dao;
import com.codeup.booknova.domain.Loan;
import com.codeup.booknova.dao.DatabaseConfig;
import com.codeup.booknova.util.LoggerManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date; 
import java.time.LocalDate; 
import java.util.ArrayList;
import java.util.List;

/**
 * Loan Data Access Object implementation using JDBC.
 */
public class LoanDAOImpl implements ILoanDAO {
    
    // SQL Statements
    private static final String SQL_INSERT = 
        "INSERT INTO Loan (book_id, partner_id, loan_date, due_date) VALUES (?, ?, CURDATE(), ?)";
    
    // Las correcciones SQL previas se mantienen para coincidir con su DB
    private static final String SQL_SELECT_BASE = 
        "SELECT l.loan_id, l.book_id, l.partner_id, l.loan_date, l.due_date, l.return_date, l.penalty_amount, b.title, p.identification " + 
        "FROM Loan l JOIN Book b ON l.book_id = b.book_id JOIN Partner p ON l.partner_id = p.partner_id";
    
    private static final String SQL_UPDATE = 
        "UPDATE Loan SET return_date = CURDATE(), penalty_amount = ? WHERE loan_id = ?";
    
    private static final String SQL_SELECT_BY_ID = SQL_SELECT_BASE + " WHERE l.loan_id = ?";
    
    // Find loans not yet returned (return_date IS NULL)
    private static final String SQL_FIND_UNRETURNED = SQL_SELECT_BASE + 
        " WHERE l.return_date IS NULL ORDER BY l.due_date ASC";
    
    // Find active loans for a specific partner
    private static final String SQL_FIND_ACTIVE_BY_PARTNER_ID = SQL_SELECT_BASE + 
        " WHERE l.partner_id = ? AND l.return_date IS NULL";
    
    private static final String SQL_SEARCH = SQL_SELECT_BASE + 
        " WHERE l.return_date IS NULL AND (l.loan_id = ? OR b.title LIKE ? OR p.identification LIKE ?)";

    // --------------------------------------------------------------------------
    // ResultSet Mapping Utility
    // --------------------------------------------------------------------------
    private Loan mapResultSetToLoan(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setLoanId(rs.getInt("loan_id"));
        loan.setBookId(rs.getInt("book_id"));
        loan.setPartnerId(rs.getInt("partner_id"));
        loan.setPenaltyAmount(rs.getDouble("penalty_amount")); 
        
        // CORRECCIÓN DE FECHAS: Mapeo de SQL Date a Java LocalDateTime (usando .atStartOfDay())
        java.sql.Date loanDateSql = rs.getDate("loan_date");
        if (loanDateSql != null) {
            // Conversión de LocalDate a LocalDateTime
            loan.setLoanDate(loanDateSql.toLocalDate().atStartOfDay()); 
        }

        java.sql.Date dueDateSql = rs.getDate("due_date");
        if (dueDateSql != null) {
            // Conversión de LocalDate a LocalDateTime
            loan.setDueDate(dueDateSql.toLocalDate().atStartOfDay());
        }

        java.sql.Date returnDateSql = rs.getDate("return_date");
        if (returnDateSql != null) {
            // Conversión de LocalDate a LocalDateTime
            loan.setReturnDate(returnDateSql.toLocalDate().atStartOfDay());
            loan.setReturned(true);
        } else {
            loan.setReturnDate(null);
            loan.setReturned(false);
        }
        
        // Optional fields from JOINs (para título e identificación de socio)
        try {
            rs.findColumn("title"); 
            loan.setBookTitle(rs.getString("title"));
            
            // Usamos "identification" según la estructura de su tabla Partner
            rs.findColumn("identification");
            loan.setPartnerIdNumber(rs.getString("identification"));
        } catch (SQLException ignore) {
            // Ignorar si las columnas de JOIN no están presentes (ej: findById)
        }

        return loan;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: create (Register a new loan)
    // --------------------------------------------------------------------------
    @Override
    public void create(Loan loan) throws SQLException {
        LoggerManager.logInfo("DAO [POST]: /api/loans -> Creating loan for book ID: " + loan.getBookId());
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, loan.getBookId());
            stmt.setInt(2, loan.getPartnerId());
            
            // Due date: Converting LocalDate to java.sql.Date
            // Se asume que getDueDate() retorna un LocalDate o se convierte desde LocalDateTime
            LocalDate dueDate = loan.getDueDate().toLocalDate(); 
            stmt.setDate(3, Date.valueOf(dueDate)); 
            
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    loan.setLoanId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error creating loan for book ID: " + loan.getBookId(), e);
            throw e;
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: update (Mainly used for returns)
    // --------------------------------------------------------------------------
    @Override
    public void update(Loan loan) throws SQLException {
        LoggerManager.logInfo("DAO [PUT]: /api/loans -> Returning loan ID: " + loan.getLoanId());
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            
            stmt.setDouble(1, loan.getPenaltyAmount());
            stmt.setInt(2, loan.getLoanId());
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error updating/returning loan ID: " + loan.getLoanId(), e);
            throw e;
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findById
    // --------------------------------------------------------------------------
    @Override
    public Loan findById(int loanId) throws SQLException {
        Loan loan = null;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ID)) {
            
            stmt.setInt(1, loanId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    loan = mapResultSetToLoan(rs);
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error searching loan by ID: " + loanId, e);
            throw e;
        }
        return loan;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findActiveLoansByPartnerId
    // --------------------------------------------------------------------------
    @Override
    public List<Loan> findActiveLoansByPartnerId(int partnerId) throws SQLException {
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ACTIVE_BY_PARTNER_ID)) {
            
            stmt.setInt(1, partnerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapResultSetToLoan(rs));
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error finding active loans for partner ID: " + partnerId, e);
            throw e;
        }
        return loans;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findUnreturnedLoans
    // --------------------------------------------------------------------------
    @Override
    public List<Loan> findUnreturnedLoans() throws SQLException {
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_FIND_UNRETURNED)) {
            
            while (rs.next()) {
                loans.add(mapResultSetToLoan(rs));
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error listing all unreturned loans", e);
            throw e;
        }
        return loans;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: search
    // --------------------------------------------------------------------------
    @Override
    public List<Loan> search(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            return findUnreturnedLoans();
        }
        
        List<Loan> loans = new ArrayList<>();
        String searchParam = "%" + query.trim() + "%";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SEARCH)) {
            
            try {
                // If it's a number, use it for loan_id search
                Integer.parseInt(query.trim());
                stmt.setString(1, query.trim()); 
            } catch (NumberFormatException e) {
                // If not a number, set to "0" to search only title and identification
                stmt.setString(1, "0"); 
            }
            
            // Search by book title or partner ID number (identification)
            stmt.setString(2, searchParam); 
            stmt.setString(3, searchParam);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapResultSetToLoan(rs));
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error searching unreturned loans: " + query, e);
            throw e;
        }
        return loans;
    }
}
