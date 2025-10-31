/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.dao;
import com.codeup.booknova.domain.Book;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author Coder
 */
public interface IBookDAO {
    
    // CRUD Básico
    void create(Book book) throws SQLException;
    void update(Book book) throws SQLException;
    Book findById(int bookId) throws SQLException;
    List<Book> findAll() throws SQLException;
    List<Book> search(String query) throws SQLException;
    
    // Método clave para la Validación de ISBN único (Requisito 1b)
    Book findByIsbn(String isbn) throws SQLException;
    
    // Método para la gestión de Préstamos (actualiza el stock disponible)
    void updateAvailableStock(int bookId, int delta) throws SQLException;
}