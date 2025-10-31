/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.dao;
import com.codeup.booknova.domain.User;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author Coder
 */
/*Interfaz /cotrato*/
// Define el contrato de persistencia para la entidad User
public interface IUserDAO {
    
    // Metodo clave para el Login
    User findByUsername(String username) throws SQLException;
    
    // CRUD: necesario para la gestion de usuarios
    void create(User user) throws SQLException;
    void update(User user) throws SQLException;
    User findById(int userId) throws SQLException;
    List<User> findAll() throws SQLException;
}
