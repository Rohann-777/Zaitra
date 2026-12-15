package com.example.textile.exception;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * Erreurs de l'interface Thymeleaf : page d'erreur avec un message comprehensible
 * et le code HTTP adapte.
 */
@ControllerAdvice(basePackages = "com.example.textile.controller.web")
public class WebExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.NOT_FOUND, "Introuvable", ex.getMessage());
    }

    @ExceptionHandler(InvalidOperationException.class)
    public String handleInvalidOperation(InvalidOperationException ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.UNPROCESSABLE_ENTITY, "Operation impossible", ex.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.BAD_REQUEST, "Operation impossible", ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public String handleConflict(ConflictException ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.CONFLICT, "Conflit", ex.getMessage());
    }

    /** Donnees refusees par la validation de la couche service (ex : quantite negative, responsable vide). */
    @ExceptionHandler(ConstraintViolationException.class)
    public String handleConstraintViolation(ConstraintViolationException ex, Model model, HttpServletResponse response) {
        String messages = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .distinct()
                .collect(Collectors.joining(" ; "));
        return page(model, response, HttpStatus.BAD_REQUEST, "Donnees invalides", messages);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public String handleMissingParameter(MissingServletRequestParameterException ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.BAD_REQUEST, "Donnees invalides",
                "Le champ '" + ex.getParameterName() + "' est obligatoire.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleTypeMismatch(MethodArgumentTypeMismatchException ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.BAD_REQUEST, "Donnees invalides",
                "La valeur '" + ex.getValue() + "' n'est pas valide pour le champ '" + ex.getName() + "'.");
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public String handleUnknownProperty(PropertyReferenceException ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.BAD_REQUEST, "Tri impossible",
                "Le critere de tri '" + ex.getPropertyName() + "' n'existe pas.");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public String handleOptimisticLock(OptimisticLockingFailureException ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.CONFLICT, "Modification concurrente",
                "Cette commande vient d'etre modifiee par quelqu'un d'autre. Rechargez la page puis recommencez.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrity(DataIntegrityViolationException ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.CONFLICT, "Conflit",
                "L'operation entre en conflit avec les donnees existantes.");
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception ex, Model model, HttpServletResponse response) {
        return page(model, response, HttpStatus.INTERNAL_SERVER_ERROR, "Erreur", "Une erreur inattendue est survenue.");
    }

    private String page(Model model, HttpServletResponse response, HttpStatus status, String title, String message) {
        response.setStatus(status.value());
        model.addAttribute("title", title);
        model.addAttribute("message", message);
        return "error/error";
    }
}
