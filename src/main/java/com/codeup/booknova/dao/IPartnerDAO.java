/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.dao;

import com.codeup.booknova.domain.Partner;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface for Partner Data Access Object (DAO).
 */
public interface IPartnerDAO {
    
    // CRUD Operations
    void create(Partner partner) throws SQLException;
    void update(Partner partner) throws SQLException;
    
    // Note: We use logical delete (setting isActive=false) instead of hard delete
    void delete(int partnerId) throws SQLException; 
    
    Partner findById(int partnerId) throws SQLException;
    List<Partner> findAll() throws SQLException;
    
    // Search by name, last name, or ID number
    List<Partner> search(String query) throws SQLException; 
    
    // Validation: Ensures the ID number is unique (Business Requirement)
    Partner findByIdentificationNumber(String identificationNumber) throws SQLException;
}
