/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.dao;

import com.codeup.booknova.domain.Book;
import com.codeup.booknova.dao.DatabaseConfig;
import com.codeup.booknova.util.LoggerManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Coder
 */
public class BookDAOImpl implements IBookDAO {

    // 1. SQL STATEMENTS (7 DATA COLUMNS)
    private static final String SQL_INSERT = 
        "INSERT INTO Book (isbn, title, author, category, reference_price, total_copies, stock, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, TRUE)";
    private static final String SQL_SELECT_BASE = 
        "SELECT book_id, isbn, title, author, category, reference_price, total_copies, stock, is_active FROM Book";
    
    private static final String SQL_SELECT_ALL = SQL_SELECT_BASE;
    private static final String SQL_SELECT_BY_ID = SQL_SELECT_BASE + " WHERE book_id = ?";
    private static final String SQL_SELECT_BY_ISBN = SQL_SELECT_BASE + " WHERE isbn = ?";
    
    // SQL for filtering by title, author, or ISBN (Needed for search method)
    private static final String SQL_SEARCH = SQL_SELECT_BASE + 
        " WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ?";
    
    // UPDATE without modifying the available stock, which is handled by loans
    private static final String SQL_UPDATE = 
        "UPDATE Book SET isbn = ?, title = ?, author = ?, category = ?, reference_price = ?, total_copies = ?, is_active = ? WHERE book_id = ?";
    
    // 'stock' in DB is available stock, 'total_copies' is the total
    private static final String SQL_UPDATE_AVAILABLE_STOCK = 
        "UPDATE Book SET stock = stock + ? WHERE book_id = ?"; 

    // --------------------------------------------------------------------------
    // ResultSet Mapping
    // --------------------------------------------------------------------------
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getInt("book_id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        
        // Mapping new columns:
        book.setCategory(rs.getString("category"));
        book.setReferencePrice(rs.getDouble("reference_price"));
        book.setTotalCopies(rs.getInt("total_copies"));
        
        // Maps 'stock' (DB) to 'availableStock' (Java POJO)
        book.setAvailableStock(rs.getInt("stock"));
        book.setActive(rs.getBoolean("is_active"));
        return book;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findByIsbn
    // --------------------------------------------------------------------------
    @Override
    public Book findByIsbn(String isbn) throws SQLException {
        Book book = null;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ISBN)) {
            
            stmt.setString(1, isbn);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    book = mapResultSetToBook(rs);
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error searching book by ISBN: " + isbn, e);
            throw e;
        }
        return book;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: create
    // --------------------------------------------------------------------------
    @Override
    public void create(Book book) throws SQLException {
        LoggerManager.logInfo("DAO [POST]: /api/books -> Creating book: " + book.getIsbn());
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            
            // Parameters for the 4 new columns
            stmt.setString(4, book.getCategory() != null ? book.getCategory() : "GENERAL");
            stmt.setDouble(5, book.getReferencePrice());
            stmt.setInt(6, book.getTotalCopies()); 
            
            // 'stock' (available) is initialized equal to 'totalCopies'
            stmt.setInt(7, book.getTotalCopies()); 
            
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    book.setBookId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error creating book: " + book.getTitle(), e);
            throw e;
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findAll
    // --------------------------------------------------------------------------
    @Override
    public List<Book> findAll() throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_SELECT_ALL)) {
            
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error listing all books", e);
            throw e;
        }
        return books;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: search (Filtering by Title, Author, or ISBN)
    // --------------------------------------------------------------------------
    @Override
    public List<Book> search(String query) throws SQLException {
        List<Book> books = new ArrayList<>();
        // The LIKE parameter requires wildcards (%)
        String searchParam = "%" + query.toLowerCase() + "%";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SEARCH)) {
            
            // Use the same parameter for the 3 fields
            stmt.setString(1, searchParam);
            stmt.setString(2, searchParam);
            stmt.setString(3, searchParam);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapResultSetToBook(rs));
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error searching books: " + query, e);
            throw e;
        }
        return books;
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: update (For editing book data)
    // --------------------------------------------------------------------------
    @Override
    public void update(Book book) throws SQLException {
        LoggerManager.logInfo("DAO [PUT]: /api/books -> Updating book: " + book.getBookId());
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            
            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getCategory());
            stmt.setDouble(5, book.getReferencePrice());
            stmt.setInt(6, book.getTotalCopies());
            stmt.setBoolean(7, book.isActive());
            stmt.setInt(8, book.getBookId());
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error updating book: " + book.getBookId(), e);
            throw e;
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findById
    // --------------------------------------------------------------------------
    @Override
    public Book findById(int bookId) throws SQLException {
        Book book = null;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ID)) {
            
            stmt.setInt(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    book = mapResultSetToBook(rs);
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error searching book by ID: " + bookId, e);
            throw e;
        }
        return book;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: updateAvailableStock (For Loans and Returns)
    // --------------------------------------------------------------------------
    @Override
    public void updateAvailableStock(int bookId, int delta) throws SQLException {
        LoggerManager.logInfo("DAO [PATCH]: /api/books/stock -> Updating stock for book: " + bookId + " by delta: " + delta);
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_AVAILABLE_STOCK)) {
            
            stmt.setInt(1, delta);
            stmt.setInt(2, bookId);
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error updating book stock for ID: " + bookId, e);
            throw e;
        }
    }
}
