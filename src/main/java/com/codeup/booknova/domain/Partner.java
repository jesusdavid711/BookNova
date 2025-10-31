/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.domain;
import java.time.LocalDateTime;

/**
 * Domain model for a Partner (Library Member).
 * The identificationNumber is the unique identifier (like DNI/ID).
 */
public class Partner {

    private int partnerId; // Primary Key
    private String identificationNumber; // Unique ID (e.g., DNI, Passport)
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private boolean isActive; // True/False status
    private LocalDateTime createdAt;
    
    // Default constructor
    public Partner() {
        this.isActive = true; // Default active
        this.createdAt = LocalDateTime.now();
    }

    // --- Getters and Setters ---

    public int getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(int partnerId) {
        this.partnerId = partnerId;
    }

    public String getIdentificationNumber() {
        return identificationNumber;
    }

    public void setIdentificationNumber(String identificationNumber) {
        this.identificationNumber = identificationNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
