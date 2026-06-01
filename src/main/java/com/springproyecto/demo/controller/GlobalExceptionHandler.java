package com.springproyecto.demo.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;

// 👇 IMPORTS LOG4J
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 👇 LOGGER
    private static final Logger logger = LogManager.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public String handleError500(Exception ex, Model model, HttpServletRequest request) {

        // 🔴 ERROR GRAVE
        logger.error("Error 500 en URL: " + request.getRequestURL(), ex);

        model.addAttribute("error", ex.getMessage());
        model.addAttribute("url", request.getRequestURL());
        return "error/500";
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public String handleError404(NoHandlerFoundException ex, Model model) {

        // 🟡 ERROR CONTROLADO
        logger.warn("Error 404 - URL no encontrada: " + ex.getRequestURL());

        model.addAttribute("url", ex.getRequestURL());
        return "error/404";
    }
}