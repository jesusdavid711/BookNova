/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.ui;
import com.codeup.booknova.domain.Book;
import com.codeup.booknova.exception.DuplicateISBNException;
import com.codeup.booknova.service.IBookService;
import com.codeup.booknova.service.BookServiceImpl;
import com.codeup.booknova.util.LoggerManager;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import java.time.format.DateTimeParseException;
/**
 *
 * @author Coder
 */
public class BookController {

    private final IBookService bookService = new BookServiceImpl();

    // --------------------------------------------------------------------------
    // Displays the book management menu and directs the action
    // --------------------------------------------------------------------------
    public void showBookMenu() {
        // "Edit Book" option added for full CRUD functionality
        String[] options = {"Register New Book", "List/Search Books", "Edit Book", "Return to Main Menu"};
        int choice;

        do {
            choice = JOptionPane.showOptionDialog(
                null,
                "Book Management. Select an option:",
                "Book Module",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            try {
                switch (choice) {
                    case 0:
                        showCreateBookDialog();
                        break;
                    case 1:
                        showListBooksDialog();
                        break;
                    case 2: // Executes the Edit action
                        showEditBookDialog();
                        break;
                    case 3: // Return to Main Menu
                    case JOptionPane.CLOSED_OPTION:
                        return;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Database Error: Check console/log.", "Error", JOptionPane.ERROR_MESSAGE);
                LoggerManager.logSevere("DB Error in BookController", e);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "An unexpected error occurred: " + e.getMessage(), "General Error", JOptionPane.ERROR_MESSAGE);
                LoggerManager.logSevere("Unexpected error in BookController", e);
            }
        } while (true);
    }

    // --------------------------------------------------------------------------
    // Dialog for creating a new book (Inputs all 7 fields)
    // --------------------------------------------------------------------------
    private void showCreateBookDialog() throws SQLException {
        // Input logic for all required fields... (omitted for brevity, assume valid methods)
        String isbn = JOptionPane.showInputDialog("ISBN:");
        if (isbn == null || isbn.trim().isEmpty()) return;

        String title = JOptionPane.showInputDialog("Title:");
        if (title == null || title.trim().isEmpty()) return;

        String author = JOptionPane.showInputDialog("Author:");
        if (author == null || author.trim().isEmpty()) return;

        String category = JOptionPane.showInputDialog("Category:");
        if (category == null || category.trim().isEmpty()) return;

        // Price Input and Validation
        double price;
        while (true) {
            String priceStr = JOptionPane.showInputDialog("Reference Price (e.g., 19.99):");
            if (priceStr == null) return;
            try {
                price = Double.parseDouble(priceStr.trim());
                if (price < 0) {
                    JOptionPane.showMessageDialog(null, "Error: Price cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error: Price must be a valid number (e.g., 15.50).", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        // Total Copies Input and Validation
        int totalCopies;
        while (true) {
            String copiesStr = JOptionPane.showInputDialog("Total Copies (Initial Stock):");
            if (copiesStr == null) return;

            try {
                totalCopies = Integer.parseInt(copiesStr.trim());
                if (totalCopies <= 0) {
                    JOptionPane.showMessageDialog(null, "Error: Must enter at least one copy.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error: Total copies must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        // Execution
        try {
            Book newBook = new Book();
            newBook.setIsbn(isbn.trim());
            newBook.setTitle(title.trim());
            newBook.setAuthor(author.trim());
            newBook.setCategory(category.trim());
            newBook.setReferencePrice(price);
            newBook.setTotalCopies(totalCopies);
            
            // The service (calling DAO) will initialize availableStock = totalCopies
            bookService.registerBook(newBook);

            JOptionPane.showMessageDialog(null, "Book successfully registered. ID: " + newBook.getBookId(), "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (DuplicateISBNException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            LoggerManager.logWarning("Validation Error: Duplicate ISBN attempt: " + isbn);
        }
    }

    // --------------------------------------------------------------------------
    // Dialog for listing and searching books
    // --------------------------------------------------------------------------
    private void showListBooksDialog() throws SQLException {
        String query = JOptionPane.showInputDialog(null,
                "Enter Title, Author, or ISBN to search (Leave empty to list all):",
                "Search Books",
                JOptionPane.PLAIN_MESSAGE);

        if (query == null) return; // User canceled

        List<Book> books = bookService.search(query.trim());

        if (books.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No books found matching the search criteria.", "Result", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Build the result table
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s | %-15s | %-20s | %-15s | %-7s | %-5s\n",
                "ID", "ISBN", "TITLE", "AUTHOR", "COPIES", "AVAIL."));
        sb.append("--------------------------------------------------------------------------------\n");

        for (Book book : books) {
            sb.append(String.format("%-5d | %-15s | %-20s | %-15s | %-7d | %-5d\n",
                    book.getBookId(),
                    book.getIsbn(),
                    book.getTitle().length() > 20 ? book.getTitle().substring(0, 17) + "..." : book.getTitle(),
                    book.getAuthor().length() > 15 ? book.getAuthor().substring(0, 12) + "..." : book.getAuthor(),
                    book.getTotalCopies(),
                    book.getAvailableStock()
            ));
        }

        JOptionPane.showMessageDialog(null, sb.toString(), "Book Catalog (" + books.size() + " found)", JOptionPane.PLAIN_MESSAGE);
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Dialog for editing a book (Requirement 1a)
    // --------------------------------------------------------------------------
    private void showEditBookDialog() throws SQLException {
        String idStr = JOptionPane.showInputDialog("Enter the ID of the book to edit:");
        if (idStr == null || idStr.trim().isEmpty()) return;

        int bookId;
        try {
            bookId = Integer.parseInt(idStr.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error: ID must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Search for the existing book
        Book existingBook = bookService.findById(bookId);
        if (existingBook == null) {
            JOptionPane.showMessageDialog(null, "No book found with ID: " + bookId, "Not Found", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 2. Prompt for new values (using current value as default)
        
        String newIsbn = JOptionPane.showInputDialog("Current ISBN: " + existingBook.getIsbn() + "\nEnter new ISBN (or cancel):", existingBook.getIsbn());
        if (newIsbn == null || newIsbn.trim().isEmpty()) return; 

        String newTitle = JOptionPane.showInputDialog("Current Title: " + existingBook.getTitle() + "\nEnter new Title:", existingBook.getTitle());
        if (newTitle == null || newTitle.trim().isEmpty()) return;

        String newAuthor = JOptionPane.showInputDialog("Current Author: " + existingBook.getAuthor() + "\nEnter new Author:", existingBook.getAuthor());
        if (newAuthor == null || newAuthor.trim().isEmpty()) return;
        
        String newCategory = JOptionPane.showInputDialog("Current Category: " + existingBook.getCategory() + "\nEnter new Category:", existingBook.getCategory());
        if (newCategory == null || newCategory.trim().isEmpty()) return;


        // 3. Get the rest of the fields (validating numeric format)
        
        // Reference Price
        double newPrice = existingBook.getReferencePrice();
        String priceStr = JOptionPane.showInputDialog("Current Price: " + existingBook.getReferencePrice() + "\nEnter new Price:", String.valueOf(existingBook.getReferencePrice()));
        if (priceStr == null) return;
        try {
            newPrice = Double.parseDouble(priceStr.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Warning: Invalid price. Previous price will be maintained.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
        
        // Total Copies
        int newTotalCopies = existingBook.getTotalCopies();
        String copiesStr = JOptionPane.showInputDialog("Current Total Copies: " + existingBook.getTotalCopies() + "\nEnter new Total Copies:", String.valueOf(existingBook.getTotalCopies()));
        if (copiesStr == null) return;
        try {
            newTotalCopies = Integer.parseInt(copiesStr.trim());
            // Business logic check: Total copies cannot be less than available stock
            if (newTotalCopies < existingBook.getAvailableStock()) {
                 JOptionPane.showMessageDialog(null, "Error: Total copies cannot be less than current available stock ("+existingBook.getAvailableStock()+"). Previous value will be maintained.", "Warning", JOptionPane.WARNING_MESSAGE);
                 newTotalCopies = existingBook.getTotalCopies();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Warning: Invalid copies input. Previous total copies will be maintained.", "Warning", JOptionPane.WARNING_MESSAGE);
        }

        // 4. Update POJO and call the service
        try {
            Book updatedBook = existingBook; // Use the same object to keep the ID
            
            updatedBook.setIsbn(newIsbn.trim());
            updatedBook.setTitle(newTitle.trim());
            updatedBook.setAuthor(newAuthor.trim());
            updatedBook.setCategory(newCategory.trim());
            updatedBook.setReferencePrice(newPrice);
            updatedBook.setTotalCopies(newTotalCopies);
            
            // Calls the service, which internally validates ISBN uniqueness
            bookService.updateBook(updatedBook);

            JOptionPane.showMessageDialog(null, "Book ID " + bookId + " updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (DuplicateISBNException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            LoggerManager.logWarning("Validation Error: Duplicate ISBN attempt on update: " + newIsbn);
        } catch (IllegalArgumentException e) {
             JOptionPane.showMessageDialog(null, "Update error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
