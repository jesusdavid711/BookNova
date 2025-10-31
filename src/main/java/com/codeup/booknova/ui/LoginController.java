/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.ui;
import com.codeup.booknova.domain.User;
import com.codeup.booknova.exception.AuthenticationException;
import com.codeup.booknova.exception.InactiveUserException;
import com.codeup.booknova.service.IUserService;
import com.codeup.booknova.service.UserServiceImpl;
import com.codeup.booknova.util.LoggerManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;
/**
 *
 * @author Coder
 */
public class LoginController {

    private final IUserService userService = new UserServiceImpl();

    /**
     * Muestra la interfaz de login y gestiona la autenticacion.
     * @return El objeto User autenticado en caso de éxito.
     */
    public User showLogin() {
        String username = JOptionPane.showInputDialog(null, 
                "Ingrese su nombre de usuario (ej. admin_user):", "Login LibroNova", JOptionPane.PLAIN_MESSAGE);
        
        // Si el usuario cancela o cierra
        if (username == null || username.trim().isEmpty()) {
            return null; 
        }

        String password = JOptionPane.showInputDialog(null, 
                "Ingrese su contraseña (ej. pass123):", "Login LibroNova", JOptionPane.PLAIN_MESSAGE);
        
        if (password == null) {
             return null;
        }

        try {
            // Llama a la lógica de negocio (FASE 5)
            User authenticatedUser = userService.login(username, password);
            
            JOptionPane.showMessageDialog(null, 
                    "¡Bienvenido(a), " + authenticatedUser.getUsername() + "!", 
                    "Login Exitoso", 
                    JOptionPane.INFORMATION_MESSAGE);
            
            return authenticatedUser;

        } catch (InactiveUserException e) {
            // Error de Negocio (FASE 4), se muestra el mensaje específico
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Acceso", JOptionPane.WARNING_MESSAGE);
            LoggerManager.logSevere("Login UI Error: Inactive User", e);
        } catch (AuthenticationException e) {
            // Error de Credenciales (FASE 4)
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
            LoggerManager.logSevere("Login UI Error: Invalid Credentials", e);
        } catch (SQLException e) {
            // Error grave de Base de Datos (FASE 3)
            JOptionPane.showMessageDialog(null, 
                    "Error de conexión con la base de datos. Verifique la consola/log.", 
                    "Error Interno", JOptionPane.ERROR_MESSAGE);
            LoggerManager.logSevere("Login UI Error: SQL Error", e);
        }
        
        return null; // El login falló
    }
}
