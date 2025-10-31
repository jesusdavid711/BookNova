/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.dao;
import com.codeup.booknova.domain.User;
import com.codeup.booknova.util.LoggerManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
/**
 *
 * @author Coder
 */
/*Implementacion codigo jdbcque se ve en la interfaz consultas a sql*/
public class UserDAOImpl implements IUserDAO {

    private static final String SQL_SELECT_BY_USERNAME = 
        "SELECT user_id, username, password, role, is_active, created_at FROM User WHERE username = ?";
    
    private static final String SQL_INSERT = 
        "INSERT INTO User (username, password, role, is_active) VALUES (?, ?, ?, ?)";
    
    // --------------------------------------------------------------------------
    // IMPLEMENTACIÓN: findByUsername (Login)
    // --------------------------------------------------------------------------
    @Override
    public User findByUsername(String username) throws SQLException {
        User user = null;
        // Registro de traza (Requisito 2)
        LoggerManager.logInfo("DAO [GET]: /api/users/" + username);
        
        // Uso de try-with-resources para cerrar conexion y recursos (Requisito 4)
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_USERNAME)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password")); 
                    user.setRole(rs.getString("role"));
                    user.setActive(rs.getBoolean("is_active"));
                    // createdAt (la logica real mapearia el timestamp)
                }
            }
        } catch (SQLException e) {
            // Registrar la falla de DB (Requisito 6)
            LoggerManager.logSevere("Database error while finding user: " + username, e);
            throw e; 
        }
        return user;
    }

    // --------------------------------------------------------------------------
    // IMPLEMENTACIÓN: create (CRUD)
    // --------------------------------------------------------------------------
    @Override
    public void create(User user) throws SQLException {
        LoggerManager.logInfo("DAO [POST]: /api/users -> Creating user: " + user.getUsername());
        
        // Uso de try-with-resources para cerrar conexion y recursos (Requisito 4)
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole());
            stmt.setBoolean(4, user.isActive());
            
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setUserId(rs.getInt(1)); // Asigna el ID generado
                }
            }
        } catch (SQLException e) {
            LoggerManager.logSevere("Database error while creating user: " + user.getUsername(), e);
            throw e;
        }
    }
    
    // TAREAS PENDIENTES: Implementar update, findById, findAll
    @Override
    public void update(User user) throws SQLException {
        // Logica de actualizacion
    }
    
    @Override
    public User findById(int userId) throws SQLException { 
        // Logica de busqueda por ID
        return null; 
    }
    
    @Override
    public List<User> findAll() throws SQLException { 
        // Logica de listado de usuarios
        return null; 
    }
}
