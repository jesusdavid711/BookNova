/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.service;
import com.codeup.booknova.domain.User;
import com.codeup.booknova.exception.AuthenticationException;
import com.codeup.booknova.exception.InactiveUserException;
import java.sql.SQLException;
/**
 *
 * @author Coder
 */
public interface IUserService {
    
    // Define que el metodo login lanza nuestras excepciones personalizadas
    User login(String username, String password) 
            throws SQLException, AuthenticationException, InactiveUserException;

    void create(User user) throws SQLException;
}
