/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.ui;

import com.codeup.booknova.domain.Partner;
import com.codeup.booknova.exception.DuplicatePartnerIDException;
import com.codeup.booknova.service.IPartnerService;
import com.codeup.booknova.service.PartnerServiceImpl;
import com.codeup.booknova.util.LoggerManager;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Controller class to handle the Partner Management Module UI (via JOptionPane).
 * Implements CRUD operations for partners.
 */
public class PartnerController {

    private final IPartnerService partnerService = new PartnerServiceImpl();

    // --------------------------------------------------------------------------
    // Displays the partner management menu and directs the action
    // --------------------------------------------------------------------------
    public void showPartnerMenu() {
        String[] options = {"Register New Partner", "List/Search Partners", "Edit Partner", "Delete Partner", "Return to Main Menu"};
        int choice;

        do {
            choice = JOptionPane.showOptionDialog(
                null,
                "Partner Management. Select an option:",
                "Partner Module",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            try {
                switch (choice) {
                    case 0:
                        showCreatePartnerDialog();
                        break;
                    case 1:
                        showListPartnersDialog();
                        break;
                    case 2:
                        showEditPartnerDialog();
                        break;
                    case 3:
                        showDeletePartnerDialog();
                        break;
                    case 4: // Return to Main Menu
                    case JOptionPane.CLOSED_OPTION:
                        return;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Database Error: Check console/log.", "Error", JOptionPane.ERROR_MESSAGE);
                LoggerManager.logSevere("DB Error in PartnerController", e);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "An unexpected error occurred: " + e.getMessage(), "General Error", JOptionPane.ERROR_MESSAGE);
                LoggerManager.logSevere("Unexpected error in PartnerController", e);
            }
        } while (true);
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Dialog for creating a new partner
    // --------------------------------------------------------------------------
    private void showCreatePartnerDialog() throws SQLException {
        // Input logic
        String idNumber = JOptionPane.showInputDialog("Identification Number (Unique ID):");
        if (idNumber == null || idNumber.trim().isEmpty()) return;

        String firstName = JOptionPane.showInputDialog("First Name:");
        if (firstName == null || firstName.trim().isEmpty()) return;

        String lastName = JOptionPane.showInputDialog("Last Name:");
        if (lastName == null || lastName.trim().isEmpty()) return;

        String email = JOptionPane.showInputDialog("Email:");
        if (email == null || email.trim().isEmpty()) return;

        String phone = JOptionPane.showInputDialog("Phone Number:");
        // Phone can be empty, but we trim it
        if (phone == null) phone = "";
        
        // Execution
        try {
            Partner newPartner = new Partner();
            newPartner.setIdentificationNumber(idNumber.trim());
            newPartner.setFirstName(firstName.trim());
            newPartner.setLastName(lastName.trim());
            newPartner.setEmail(email.trim());
            newPartner.setPhoneNumber(phone.trim());
            
            partnerService.registerPartner(newPartner);

            JOptionPane.showMessageDialog(null, "Partner successfully registered. ID: " + newPartner.getPartnerId(), "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (DuplicatePartnerIDException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            LoggerManager.logWarning("Validation Error: Duplicate Partner ID attempt: " + idNumber);
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Dialog for editing a partner
    // --------------------------------------------------------------------------
    private void showEditPartnerDialog() throws SQLException {
        String idStr = JOptionPane.showInputDialog("Enter the ID of the partner to edit:");
        if (idStr == null || idStr.trim().isEmpty()) return;

        int partnerId;
        try {
            partnerId = Integer.parseInt(idStr.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error: ID must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Search for the existing partner
        Partner existingPartner = partnerService.findById(partnerId);
        if (existingPartner == null) {
            JOptionPane.showMessageDialog(null, "No partner found with ID: " + partnerId, "Not Found", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 2. Prompt for new values (using current value as default)
        
        String newIdNumber = JOptionPane.showInputDialog("Current ID Number: " + existingPartner.getIdentificationNumber() + "\nEnter new ID Number (or cancel):", existingPartner.getIdentificationNumber());
        if (newIdNumber == null || newIdNumber.trim().isEmpty()) return; 

        String newFirstName = JOptionPane.showInputDialog("Current First Name: " + existingPartner.getFirstName() + "\nEnter new First Name:", existingPartner.getFirstName());
        if (newFirstName == null || newFirstName.trim().isEmpty()) return;

        String newLastName = JOptionPane.showInputDialog("Current Last Name: " + existingPartner.getLastName() + "\nEnter new Last Name:", existingPartner.getLastName());
        if (newLastName == null || newLastName.trim().isEmpty()) return;
        
        String newEmail = JOptionPane.showInputDialog("Current Email: " + existingPartner.getEmail() + "\nEnter new Email:", existingPartner.getEmail());
        if (newEmail == null || newEmail.trim().isEmpty()) return;
        
        String newPhone = JOptionPane.showInputDialog("Current Phone: " + existingPartner.getPhoneNumber() + "\nEnter new Phone:", existingPartner.getPhoneNumber());
        if (newPhone == null) newPhone = ""; // Allow phone to be cleared

        // 3. Update POJO and call the service
        try {
            Partner updatedPartner = existingPartner; 
            
            updatedPartner.setIdentificationNumber(newIdNumber.trim());
            updatedPartner.setFirstName(newFirstName.trim());
            updatedPartner.setLastName(newLastName.trim());
            updatedPartner.setEmail(newEmail.trim());
            updatedPartner.setPhoneNumber(newPhone.trim());
            
            // Calls the service, which internally validates ID uniqueness
            partnerService.updatePartner(updatedPartner);

            JOptionPane.showMessageDialog(null, "Partner ID " + partnerId + " updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (DuplicatePartnerIDException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            LoggerManager.logWarning("Validation Error: Duplicate Partner ID attempt on update: " + newIdNumber);
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Dialog for listing and searching partners
    // --------------------------------------------------------------------------
    private void showListPartnersDialog() throws SQLException {
        String query = JOptionPane.showInputDialog(null,
                "Enter Name, Last Name, or ID Number to search (Leave empty to list all active partners):",
                "Search Partners",
                JOptionPane.PLAIN_MESSAGE);

        if (query == null) return; // User canceled

        List<Partner> partners = partnerService.search(query.trim());

        if (partners.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No active partners found matching the search criteria.", "Result", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Build the result table
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s | %-15s | %-20s | %-15s | %-15s\n",
                "ID", "ID NUM", "NAME", "LAST NAME", "PHONE"));
        sb.append("--------------------------------------------------------------------------------\n");

        for (Partner partner : partners) {
            sb.append(String.format("%-5d | %-15s | %-20s | %-15s | %-15s\n",
                    partner.getPartnerId(),
                    partner.getIdentificationNumber(),
                    partner.getFirstName().length() > 20 ? partner.getFirstName().substring(0, 17) + "..." : partner.getFirstName(),
                    partner.getLastName().length() > 15 ? partner.getLastName().substring(0, 12) + "..." : partner.getLastName(),
                    partner.getPhoneNumber()
            ));
        }

        JOptionPane.showMessageDialog(null, sb.toString(), "Active Partners (" + partners.size() + " found)", JOptionPane.PLAIN_MESSAGE);
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Dialog for logically deleting a partner
    // --------------------------------------------------------------------------
    private void showDeletePartnerDialog() throws SQLException {
        String idStr = JOptionPane.showInputDialog("Enter the ID of the partner to DEACTIVATE (logical delete):");
        if (idStr == null || idStr.trim().isEmpty()) return;

        int partnerId;
        try {
            partnerId = Integer.parseInt(idStr.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error: ID must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Partner existingPartner = partnerService.findById(partnerId);
        if (existingPartner == null || !existingPartner.isActive()) {
             JOptionPane.showMessageDialog(null, "Partner with ID " + partnerId + " not found or already inactive.", "Not Found", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(null, 
                "Are you sure you want to DEACTIVATE partner ID " + partnerId + " (" + existingPartner.getFirstName() + " " + existingPartner.getLastName() + ")?",
                "Confirm Deactivation", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            partnerService.deletePartner(partnerId);
            JOptionPane.showMessageDialog(null, "Partner ID " + partnerId + " has been logically deleted (deactivated).", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
