/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.dao;

import com.codeup.booknova.domain.Partner;
import com.codeup.booknova.dao.DatabaseConfig; // Adjust import path if needed
import com.codeup.booknova.util.LoggerManager; // Adjust import path if needed
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Partner Data Access Object implementation using JDBC.
 */
public class PartnerDAOImpl implements IPartnerDAO {
    
    // SQL Statements
    private static final String SQL_INSERT = 
        "INSERT INTO Partner (identification_number, first_name, last_name, email, phone_number, is_active, created_at) VALUES (?, ?, ?, ?, ?, TRUE, NOW())";
    private static final String SQL_SELECT_BASE = 
        "SELECT partner_id, identification_number, first_name, last_name, email, phone_number, is_active, created_at FROM Partner";
    
    private static final String SQL_SELECT_ALL = SQL_SELECT_BASE + " WHERE is_active = TRUE";
    private static final String SQL_SELECT_BY_ID = SQL_SELECT_BASE + " WHERE partner_id = ?";
    private static final String SQL_SELECT_BY_ID_NUMBER = SQL_SELECT_BASE + " WHERE identification_number = ?";
    
    private static final String SQL_UPDATE = 
        "UPDATE Partner SET identification_number = ?, first_name = ?, last_name = ?, email = ?, phone_number = ? WHERE partner_id = ?";
    
    // Logical Delete (sets is_active to FALSE)
    private static final String SQL_DELETE = 
        "UPDATE Partner SET is_active = FALSE WHERE partner_id = ?";
    
    // Search by Name, Last Name, or Identification Number
    private static final String SQL_SEARCH = SQL_SELECT_BASE + 
        " WHERE is_active = TRUE AND (first_name LIKE ? OR last_name LIKE ? OR identification_number LIKE ?)";

    // --------------------------------------------------------------------------
    // ResultSet Mapping Utility
    // --------------------------------------------------------------------------
    private Partner mapResultSetToPartner(ResultSet rs) throws SQLException {
        Partner partner = new Partner();
        partner.setPartnerId(rs.getInt("partner_id"));
        partner.setIdentificationNumber(rs.getString("identification_number"));
        partner.setFirstName(rs.getString("first_name"));
        partner.setLastName(rs.getString("last_name"));
        partner.setEmail(rs.getString("email"));
        partner.setPhoneNumber(rs.getString("phone_number"));
        partner.setActive(rs.getBoolean("is_active"));
        
        // Handle LocalDateTime mapping
        if (rs.getTimestamp("created_at") != null) {
            partner.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return partner;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: create
    // --------------------------------------------------------------------------
    @Override
    public void create(Partner partner) throws SQLException {
        LoggerManager.logInfo("DAO [POST]: /api/partners -> Creating partner: " + partner.getIdentificationNumber());
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, partner.getIdentificationNumber().trim());
            stmt.setString(2, partner.getFirstName().trim());
            stmt.setString(3, partner.getLastName().trim());
            stmt.setString(4, partner.getEmail().trim());
            stmt.setString(5, partner.getPhoneNumber().trim());
            
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    partner.setPartnerId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error creating partner: " + partner.getIdentificationNumber(), e);
            throw e;
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: update
    // --------------------------------------------------------------------------
    @Override
    public void update(Partner partner) throws SQLException {
        LoggerManager.logInfo("DAO [PUT]: /api/partners -> Updating partner: " + partner.getPartnerId());
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            
            stmt.setString(1, partner.getIdentificationNumber().trim());
            stmt.setString(2, partner.getFirstName().trim());
            stmt.setString(3, partner.getLastName().trim());
            stmt.setString(4, partner.getEmail().trim());
            stmt.setString(5, partner.getPhoneNumber().trim());
            stmt.setInt(6, partner.getPartnerId());
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error updating partner: " + partner.getPartnerId(), e);
            throw e;
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: delete (Logical Delete)
    // --------------------------------------------------------------------------
    @Override
    public void delete(int partnerId) throws SQLException {
         LoggerManager.logInfo("DAO [DELETE]: /api/partners -> Logically deleting partner: " + partnerId);
         try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
            
            stmt.setInt(1, partnerId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error logically deleting partner: " + partnerId, e);
            throw e;
        }
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findById
    // --------------------------------------------------------------------------
    @Override
    public Partner findById(int partnerId) throws SQLException {
        Partner partner = null;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ID)) {
            
            stmt.setInt(1, partnerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    partner = mapResultSetToPartner(rs);
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error searching partner by ID: " + partnerId, e);
            throw e;
        }
        return partner;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findByIdentificationNumber (for uniqueness validation)
    // --------------------------------------------------------------------------
    @Override
    public Partner findByIdentificationNumber(String identificationNumber) throws SQLException {
        Partner partner = null;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ID_NUMBER)) {
            
            stmt.setString(1, identificationNumber.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    partner = mapResultSetToPartner(rs);
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error searching partner by ID Number: " + identificationNumber, e);
            throw e;
        }
        return partner;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findAll
    // --------------------------------------------------------------------------
    @Override
    public List<Partner> findAll() throws SQLException {
        List<Partner> partners = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_SELECT_ALL)) {
            
            while (rs.next()) {
                partners.add(mapResultSetToPartner(rs));
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error listing all active partners", e);
            throw e;
        }
        return partners;
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: search
    // --------------------------------------------------------------------------
    @Override
    public List<Partner> search(String query) throws SQLException {
        List<Partner> partners = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        String searchParam = "%" + query.toLowerCase().trim() + "%";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SEARCH)) {
            
            // Apply search parameter to all three fields
            stmt.setString(1, searchParam);
            stmt.setString(2, searchParam);
            stmt.setString(3, searchParam);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    partners.add(mapResultSetToPartner(rs));
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("DB Error searching partners: " + query, e);
            throw e;
        }
        return partners;
    }
}
