/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.domain;
import java.time.LocalDateTime;
/**
 * Domain model for a Loan (Transaction).
 */
public class Loan {
    
    private int loanId;
    private int bookId; // Foreign Key to Book
    private int partnerId; // Foreign Key to Partner
    private LocalDateTime loanDate;
    private LocalDateTime dueDate; // Expected return date
    private LocalDateTime returnDate; // Actual return date (null if not returned)
    private boolean isReturned; // Derived field: returnDate != null
    private double penaltyAmount;
    
    // --- Campos Opcionales para Mapeo de JOINs (¡AÑADIDOS!) ---
    private String bookTitle;
    private String partnerIdNumber; // Coincide con el nombre usado en el DAO
    
    // Default constructor
    public Loan() {
        // Automatically set loanDate upon creation
        this.loanDate = LocalDateTime.now();
        this.isReturned = false;
    }

    // --- Getters and Setters (Existentes) ---

    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(int partnerId) {
        this.partnerId = partnerId;
    }

    public LocalDateTime getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDateTime loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
        this.isReturned = (returnDate != null);
    }
    
    public boolean isReturned() {
        return isReturned;
    }
    
    // Setter for derived field (mainly for mapping from DB)
    public void setReturned(boolean isReturned) {
        this.isReturned = isReturned;
    }
    
    public double getPenaltyAmount() { 
        return penaltyAmount; 
    }
    
    public void setPenaltyAmount(double penaltyAmount) { 
        this.penaltyAmount = penaltyAmount; 
    }
    
    // --- Getters and Setters (¡AÑADIDOS PARA RESOLVER ERRORES EN DAO!) ---
    
    public String getBookTitle() {
        return bookTitle;
    }

    // Resuelve el error de setBookTitle(String) en LoanDAOImpl
    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }
    
    public String getPartnerIdNumber() {
        return partnerIdNumber;
    }

    // Resuelve el error de setPartnerIdNumber(String) en LoanDAOImpl
    public void setPartnerIdNumber(String partnerIdNumber) {
        this.partnerIdNumber = partnerIdNumber;
    }
}