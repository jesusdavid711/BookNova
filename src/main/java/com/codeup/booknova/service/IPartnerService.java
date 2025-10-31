/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.service;
import com.codeup.booknova.domain.Partner;
import com.codeup.booknova.exception.DuplicatePartnerIDException;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface for the Partner business logic services.
 * Handles validation and delegates CRUD operations to the DAO layer.
 */
public interface IPartnerService {
    
    /**
     * Registers a new partner, ensuring the identification number is unique.
     * @param partner The partner object to register.
     * @throws SQLException If a database error occurs.
     * @throws DuplicatePartnerIDException If the identification number already exists.
     */
    void registerPartner(Partner partner) throws SQLException, DuplicatePartnerIDException;
    
    /**
     * Updates an existing partner's information.
     * @param partner The partner object with updated data.
     * @throws SQLException If a database error occurs.
     * @throws DuplicatePartnerIDException If the new identification number already exists for another partner.
     */
    void updatePartner(Partner partner) throws SQLException, DuplicatePartnerIDException;
    
    /**
     * Performs a logical deletion (sets isActive=false) on a partner.
     * @param partnerId The ID of the partner to delete.
     * @throws SQLException If a database error occurs.
     */
    void deletePartner(int partnerId) throws SQLException;
    
    /**
     * Retrieves a partner by its internal ID.
     * @param partnerId The ID to search for.
     * @return The found Partner object, or null if not found.
     * @throws SQLException If a database error occurs.
     */
    Partner findById(int partnerId) throws SQLException;
    
    /**
     * Lists all active partners.
     * @return A list of all active Partner objects.
     * @throws SQLException If a database error occurs.
     */
    List<Partner> findAll() throws SQLException;
    
    /**
     * Searches active partners by first name, last name, or identification number.
     * @param query The search string.
     * @return A list of matching Partner objects.
     * @throws SQLException If a database error occurs.
     */
    List<Partner> search(String query) throws SQLException;
}
