/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.exception;

/**
 *
 * @author Coder
 */
// Excepcion generica para fallas en el login
public class AuthenticationException extends Exception { 
    // Debe tener este constructor que llama al constructor de la clase padre
    public AuthenticationException(String message) {
        super(message);
    }
}
