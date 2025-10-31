/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.service;
import com.codeup.booknova.dao.IBookDAO;
import com.codeup.booknova.dao.BookDAOImpl;
import com.codeup.booknova.domain.Book;
import com.codeup.booknova.exception.DuplicateISBNException;
import com.codeup.booknova.util.LoggerManager;
import java.sql.SQLException;
import java.util.List;

/**
 * Implementation of the Book Service interface. 
 * Handles business logic, such as ISBN validation, before delegating to the DAO layer.
 */
/**
 * Implementation of the Book Service interface. 
 * Handles business logic, such as ISBN validation, before delegating to the DAO layer.
 */
public class BookServiceImpl implements IBookService {

    private final IBookDAO bookDAO = new BookDAOImpl();

    @Override
    public void registerBook(Book book) throws SQLException, DuplicateISBNException {
        LoggerManager.logInfo("SERVICE [POST]: /api/books -> Registering book: " + book.getIsbn());
        
        // Validate unique ISBN (Requirement 1b)
        if (bookDAO.findByIsbn(book.getIsbn()) != null) {
            LoggerManager.logSevere("Validation Failed: Duplicate ISBN detected: " + book.getIsbn(), null);
            throw new DuplicateISBNException("ISBN " + book.getIsbn() + " is already registered.");
        }
        
        // Crucial: Set initial stock when a new book is registered
        if (book.getTotalCopies() > 0) {
            book.setAvailableStock(book.getTotalCopies());
        } else {
            book.setAvailableStock(0);
        }
        
        bookDAO.create(book);
        LoggerManager.logInfo("Book Registered Successfully: ID " + book.getBookId());
    }
    
    @Override
    public void updateBook(Book book) throws SQLException, DuplicateISBNException {
        // Validate required ID for update
        if (book.getBookId() <= 0) {
            throw new IllegalArgumentException("Book ID is required for update.");
        }
        
        // Validate ISBN uniqueness (Requirement 1b)
        Book existingBook = bookDAO.findByIsbn(book.getIsbn());
        
        // Check if the ISBN belongs to another book (different ID)
        if (existingBook != null && existingBook.getBookId() != book.getBookId()) {
            LoggerManager.logWarning("Update attempt failed: Duplicate ISBN detected for ID " + existingBook.getBookId());
            throw new DuplicateISBNException("Validation error: ISBN '" + book.getIsbn() + "' is already registered with another book (ID: " + existingBook.getBookId() + ").");
        }
        
        bookDAO.update(book);
        LoggerManager.logInfo("Service [PUT]: Book updated successfully. ID: " + book.getBookId());
    }

    @Override
    public List<Book> findAll() throws SQLException {
        LoggerManager.logInfo("SERVICE [GET]: /api/books -> Listing all books");
        return bookDAO.findAll();
    }
    
    @Override
    public Book findById(int bookId) throws SQLException {
        LoggerManager.logInfo("SERVICE [GET]: /api/books/" + bookId + " -> Finding book by ID");
        return bookDAO.findById(bookId);
    }
    
    @Override
    public List<Book> search(String query) throws SQLException {
        LoggerManager.logInfo("SERVICE [GET]: /api/books?q=" + query + " -> Searching books");
        if (query == null || query.trim().isEmpty()) {
            return bookDAO.findAll();
        }
        
        // Use DAO search method for efficient filtering via SQL
        return bookDAO.search(query); 
    }
    
    // ESTE MÉTODO ES REQUERIDO POR IBookService (Su Contrato)
    @Override
    public void updateStock(int bookId, int delta) throws SQLException {
         LoggerManager.logInfo("SERVICE [PATCH]: /api/books/stock/" + bookId + " -> Updating stock by delta: " + delta);
         
         // Delega la actualización al DAO con la firma que sí tiene el DAO
         bookDAO.updateAvailableStock(bookId, delta);
    }
}

