/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.ui;
import com.codeup.booknova.domain.User;
import com.codeup.booknova.util.LoggerManager;
import javax.swing.JOptionPane;

/**
 * Main Controller for the application. Displays the main menu and delegates
 * control to specific module controllers based on user selection and role.
 */
public class MainMenuController {

    // 1. Instantiate all necessary module controllers
    private final BookController bookController = new BookController();
    private final PartnerController partnerController = new PartnerController(); 
    private final LoanController loanController = new LoanController(); // NEW: Loan controller instance

    // Placeholders for future modules (User and Export)
    // private final UserController userController = new UserController();
    // private final ExportController exportController = new ExportController();


    /**
     * Shows the main menu based on the authenticated user's role.
     * @param authenticatedUser The currently logged-in user.
     */
    public void showMenu(User authenticatedUser) {
        String role = authenticatedUser.getRole();
        
        // Define menu options. ADMINs have more options.
        String[] menuOptions;
        
        if ("ADMIN".equals(role)) {
            // ADMIN Menu includes: Users, Export
            menuOptions = new String[]{"Books", "Partners", "Loans", "Users", "Export", "Exit"}; // Loans included
        } else { // ASSISTANT (Needs operational functions only)
            menuOptions = new String[]{"Books", "Partners", "Loans", "Exit"};
        }

        int choice = -1;

        // Loop continues until user chooses "Exit" or closes the window
        while (choice != menuOptions.length - 1) { 
            choice = JOptionPane.showOptionDialog(
                    null, 
                    "Welcome " + authenticatedUser.getUsername() + " (" + role + "). Select an option:", 
                    "LibroNova Main Menu", 
                    JOptionPane.DEFAULT_OPTION, 
                    JOptionPane.PLAIN_MESSAGE, 
                    null, 
                    menuOptions, 
                    menuOptions[0]
            );

            // Handle window closing or "Exit" selection
            if (choice == JOptionPane.CLOSED_OPTION || choice == menuOptions.length - 1) {
                LoggerManager.logInfo("SYSTEM: User " + authenticatedUser.getUsername() + " logged out.");
                break;
            }

            // Handle menu selection
            String selectedOption = menuOptions[choice];
            handleMenuSelection(selectedOption, authenticatedUser);
        }
    }

    /**
     * Directs control based on the selected menu option.
     * @param option The selected menu string.
     * @param user The authenticated user object.
     */
    private void handleMenuSelection(String option, User user) {
        try {
            switch (option) {
                case "Books":
                    // Call the Book Controller menu
                    bookController.showBookMenu();
                    break;
                case "Partners":
                    // Call the Partner Controller menu
                    partnerController.showPartnerMenu();
                    break;
                case "Loans":
                    // Call the Loan Controller menu (Phase 10)
                    loanController.showLoanMenu();
                    break;
                case "Users":
                    // User Management Module (ADMIN only - To be implemented)
                    JOptionPane.showMessageDialog(null, "User Management Module (To be implemented).");
                    // userController.showUserMenu();
                    break;
                case "Export":
                    // Export Module (ADMIN only - To be implemented)
                    JOptionPane.showMessageDialog(null, "Export Module (To be implemented).");
                    // exportController.showExportMenu();
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            // Catch and log any unexpected exceptions during module execution
            JOptionPane.showMessageDialog(null, "An error occurred in the module: " + e.getMessage(), "System Error", JOptionPane.ERROR_MESSAGE);
            LoggerManager.logSevere("Error executing module: " + option, e);
        }
    }
}
