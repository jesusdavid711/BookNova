/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.service;
import com.codeup.booknova.dao.IUserDAO;
import com.codeup.booknova.dao.UserDAOImpl;
import com.codeup.booknova.domain.User;
import com.codeup.booknova.exception.AuthenticationException;
import com.codeup.booknova.exception.InactiveUserException;
import com.codeup.booknova.util.LoggerManager;
import java.sql.SQLException;
import java.time.LocalDateTime; // Necesario para la propiedad createdAt del decorador
import java.util.List;

public class UserServiceImpl implements IUserService {

    private final IUserDAO userDAO = new UserDAOImpl(); 

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Login (Validations and Log Traces)
    // --------------------------------------------------------------------------
    @Override
    public User login(String username, String password) 
            throws SQLException, AuthenticationException, InactiveUserException {
        
        // 1. Start Log (simulating HTTP trace)
        LoggerManager.logInfo("SERVICE [POST]: /auth/login -> Attempting login for user: " + username);

        // 2. Find user in DB
        User user = userDAO.findByUsername(username);

        // 3. Validation 1: User not found
        if (user == null) {
            LoggerManager.logSevere("Login Failed: User not found: " + username, null);
            throw new AuthenticationException("Invalid credentials. Please verify username and password.");
        }
        
        // 4. Validation 2: Inactive User (Business Rule)
        if (!user.isActive()) { 
            LoggerManager.logSevere("Login Failed: User is inactive: " + username, null);
            throw new InactiveUserException("The user is currently inactive. Contact the administrator.");
        }

        // 5. Validation 3: Incorrect Password
        if (!user.getPassword().equals(password)) {
            LoggerManager.logSevere("Login Failed: Incorrect password for user: " + username, null);
            throw new AuthenticationException("Invalid credentials. Please verify username and password.");
        }
        
        // 6. Successful Login
        LoggerManager.logInfo("Login Successful. User: " + user.getUsername() + ", Role: " + user.getRole());
        return user;
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTATION: Create (Decorator Pattern Application)
    // --------------------------------------------------------------------------
    @Override
    public void create(User user) throws SQLException {
        // Decorator: Applies default properties (Requirement 2)
        
        // 1. role: "ASISTENTE" (Set only if no role is explicitly provided)
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("ASISTENTE");
        }
        
        // 2. status: "ACTIVO"
        user.setActive(true); 
        
        // 3. createdAt: now()
        user.setCreatedAt(LocalDateTime.now());

        LoggerManager.logInfo("SERVICE [POST]: /api/users -> Decorated and creating user: " + user.getUsername());
        
        userDAO.create(user);
    }
}
