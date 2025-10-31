/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.service;
import com.codeup.booknova.domain.Book;
import com.codeup.booknova.exception.DuplicateISBNException;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author Coder
 */
public interface IBookService {
    
    void registerBook(Book book) throws SQLException, DuplicateISBNException;
    
    // Required for editing/updating
    void updateBook(Book book) throws SQLException, DuplicateISBNException; 
    
    List<Book> findAll() throws SQLException;
    
    // Required to fetch a book by ID for editing
    Book findById(int bookId) throws SQLException; 
    
    // Required for search/filtering
    List<Book> search(String query) throws SQLException; 
    
    // Required for future loan/return logic
    void updateStock(int bookId, int delta) throws SQLException; 
}
