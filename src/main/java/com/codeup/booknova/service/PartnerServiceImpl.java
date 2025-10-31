/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.service;

import com.codeup.booknova.dao.IPartnerDAO;
import com.codeup.booknova.dao.PartnerDAOImpl;
import com.codeup.booknova.domain.Partner;
import com.codeup.booknova.exception.DuplicatePartnerIDException;
import com.codeup.booknova.util.LoggerManager;
import java.sql.SQLException;
import java.util.List;

/**
 * Implementation of IPartnerService.
 * Contains business logic and validation for Partner entities.
 */
public class PartnerServiceImpl implements IPartnerService {

    private final IPartnerDAO partnerDAO = new PartnerDAOImpl();

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: registerPartner (Handles uniqueness validation)
    // --------------------------------------------------------------------------
    @Override
    public void registerPartner(Partner partner) throws SQLException, DuplicatePartnerIDException {
        LoggerManager.logInfo("Service: Attempting to register partner with ID: " + partner.getIdentificationNumber());

        // 1. Validation: Check for duplicate Identification Number
        Partner existingPartner = partnerDAO.findByIdentificationNumber(partner.getIdentificationNumber());
        
        if (existingPartner != null) {
            throw new DuplicatePartnerIDException("Error: Partner with ID number " + partner.getIdentificationNumber() + " already exists.");
        }

        // 2. Business Logic: Ensure partner is active (already set in POJO constructor)
        // 3. Delegation to DAO
        partnerDAO.create(partner);
        LoggerManager.logInfo("Service: Partner registered successfully. ID: " + partner.getPartnerId());
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: updatePartner (Handles uniqueness validation for update)
    // --------------------------------------------------------------------------
    @Override
    public void updatePartner(Partner partner) throws SQLException, DuplicatePartnerIDException {
        LoggerManager.logInfo("Service: Attempting to update partner ID: " + partner.getPartnerId());

        // 1. Validation: Check if the new identification number conflicts with an existing one (that is NOT the current partner)
        Partner partnerWithSameId = partnerDAO.findByIdentificationNumber(partner.getIdentificationNumber());
        
        if (partnerWithSameId != null && partnerWithSameId.getPartnerId() != partner.getPartnerId()) {
            throw new DuplicatePartnerIDException("Error: The new ID number " + partner.getIdentificationNumber() + " is already assigned to another partner.");
        }

        // 2. Delegation to DAO
        partnerDAO.update(partner);
        LoggerManager.logInfo("Service: Partner updated successfully. ID: " + partner.getPartnerId());
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: deletePartner
    // --------------------------------------------------------------------------
    @Override
    public void deletePartner(int partnerId) throws SQLException {
        // Simple delegation for logical deletion (no extra business logic needed here yet)
        partnerDAO.delete(partnerId);
        LoggerManager.logInfo("Service: Partner logically deleted. ID: " + partnerId);
    }
    
    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findById
    // --------------------------------------------------------------------------
    @Override
    public Partner findById(int partnerId) throws SQLException {
        return partnerDAO.findById(partnerId);
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: findAll
    // --------------------------------------------------------------------------
    @Override
    public List<Partner> findAll() throws SQLException {
        return partnerDAO.findAll();
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: search
    // --------------------------------------------------------------------------
    @Override
    public List<Partner> search(String query) throws SQLException {
        return partnerDAO.search(query);
    }
}
