/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.domain;

import java.time.LocalDateTime;

/**
 *
 * @author Coder
 */
// Clase POJO que representa la estructura real de la tabla Book
public class Book {
    
    private int bookId;
    private String isbn; 
    private String title;
    private String author;
    
    // ATRIBUTOS NUEVOS (Que estaban en tu tabla SQL)
    private String category;
    private double referencePrice; // Mapea a DECIMAL(10, 2)
    private int totalCopies;       // Mapea a total_copies
    
    // ATRIBUTOS RENOMBRADOS
    private int availableStock;    // Mapea a stock (stock en DB = disponible en Java)
    
    private boolean isActive;
    private LocalDateTime createdAt;


    public Book() {}

    // --------------------------------------------------------------------------
    // Getters y Setters
    // --------------------------------------------------------------------------

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }
    
    // NUEVOS GETTERS/SETTERS
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getReferencePrice() {
        return referencePrice;
    }

    public void setReferencePrice(double referencePrice) {
        this.referencePrice = referencePrice;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }
    
    // RENOMBRADO
    public int getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(int availableStock) {
        this.availableStock = availableStock;
    }
    
    // ESTADO
    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
