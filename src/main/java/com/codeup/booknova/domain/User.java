/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.domain;
import java.time.LocalDateTime;
/**
 *
 * @author Coder
 */
public class User {
    // Corresponde a las columnas de la tabla User
    private int userId;
    private String username;
    private String password;
    private String role; // ADMIN / ASISTENTE
    private boolean isActive;
    private LocalDateTime createdAt;

    public User() {
    }

    // --- Getters y Setters (Necesitas generarlos en tu IDE o escribirlos) ---

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", isActive=" + isActive +
                '}';
    }
    // Necesario para comparar si dos objetos User son iguales (ej. en listas, tests)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return userId == user.userId || username.equals(user.username);
    }

    @Override
    public int hashCode() {
        // Usamos el ID o el username para generar un código único
        return java.util.Objects.hash(userId, username);
    }
}
