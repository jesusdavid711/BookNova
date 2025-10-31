/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.exception;

/**
 *
 * @author Coder
 */
// Extiende de AuthenticationException para que sea mas especifica
public class InactiveUserException extends AuthenticationException {
    // Debe tener este constructor que llama al constructor de la clase padre
    public InactiveUserException(String message) {
        super(message);
    }
}
