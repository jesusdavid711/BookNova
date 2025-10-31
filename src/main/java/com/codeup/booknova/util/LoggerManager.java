/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.codeup.booknova.util;


import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
/**
 *
 * @author Coder
 */
public class LoggerManager {
    private static final Logger LOGGER = Logger.getLogger("AppLogger");

    static {
        try {
            // Initializes the FileHandler to write to app.log
            FileHandler fh = new FileHandler("app.log", true); 
            fh.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fh);
            LOGGER.setLevel(Level.ALL); // Logs all levels
            LOGGER.info("System Initialized and Logger Configured.");
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error initializing file handler for app.log", e);
        }
    }

    // Method for severe logs (DB errors, exceptions)
    public static void logSevere(String message, Throwable exception) {
        LOGGER.log(Level.SEVERE, message, exception);
    }

    // Method for informational logs (activity, simulated HTTP calls)
    public static void logInfo(String message) {
        LOGGER.log(Level.INFO, message);
    }
    
    // NEW: Method for warning logs (e.g., validation failures, non-critical errors)
    public static void logWarning(String message) {
        LOGGER.log(Level.WARNING, message);
    }
}
