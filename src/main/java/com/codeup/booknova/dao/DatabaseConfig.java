/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.dao;


import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
/**
 *
 * @author Coder
 */
public class DatabaseConfig {
     private static final Properties PROPERTIES = new Properties();

    static {
        // Carga del archivo config.properties
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                System.err.println("Error: config.properties not found in resources folder.");
                throw new RuntimeException("Failed to load config.properties.");
            }
            PROPERTIES.load(input);
        } catch (IOException ex) {
            // Este catch maneja errores de lectura del archivo
            throw new RuntimeException("Error reading configuration file.", ex);
        }
    }
    
    /** Retorna una nueva conexión a la base de datos */
    public static Connection getConnection() throws SQLException {
        // Obtiene los valores del archivo properties
        String url = PROPERTIES.getProperty("db.url");
        String user = PROPERTIES.getProperty("db.user");
        String password = PROPERTIES.getProperty("db.password");
        
        // Retorna la conexión. La SQLException se lanza (throws) al DAO.
        return DriverManager.getConnection(url, user, password);
    }
    
    // Método MAIN TEMPORAL PARA PRUEBA DE CONEXIÓN
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Connection successful to booknova_db!");
        } catch (SQLException e) {
            System.err.println("❌ SQL Connection Error: " + e.getMessage());
        }
    }
}
