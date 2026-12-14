package com.example.textile.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice(basePackages = "com.example.textile.controller.web")
public class WebExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("title", "Introuvable");
        model.addAttribute("message", ex.getMessage());
        return "error/error";
    }

    @ExceptionHandler({BusinessException.class, InvalidOperationException.class, ConflictException.class})
    public String handleBusiness(RuntimeException ex, Model model) {
        model.addAttribute("title", "Operation impossible");
        model.addAttribute("message", ex.getMessage());
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception ex, Model model) {
        model.addAttribute("title", "Erreur");
        model.addAttribute("message", "Une erreur inattendue est survenue.");
        return "error/error";
    }
}