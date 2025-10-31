/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.codeup.booknova;
import com.codeup.booknova.domain.User;
import com.codeup.booknova.ui.LoginController;
import com.codeup.booknova.ui.MainMenuController; 
/**
 *
 * @author Coder
 */
public class Booknova {

    public static void main(String[] args) {
        
        LoginController loginController = new LoginController();
        User currentUser = loginController.showLogin();

        if (currentUser != null) {
            // Si el login fue exitoso, LLAMAMOS al Menú Principal
            MainMenuController mainMenu = new MainMenuController();
            mainMenu.showMenu(currentUser); 
        } else {
            System.out.println("Cerrando aplicación...");
        }
    }
}
