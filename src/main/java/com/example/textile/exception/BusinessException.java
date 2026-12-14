package com.example.textile.exception;

// Exception generique pour toute violation d'une regle metier
// (ex : quantite incoherente entre deux etapes de production).
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}