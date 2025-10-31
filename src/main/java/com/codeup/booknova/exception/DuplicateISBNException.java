/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.exception;

/**
 *
 * @author Coder
 */
// Requisito 1b: Se lanza si se intenta registrar un ISBN que ya existe.
public class DuplicateISBNException extends Exception {
    public DuplicateISBNException(String message) {
        super(message);
    }
}
