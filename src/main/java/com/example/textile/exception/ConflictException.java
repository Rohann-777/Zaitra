package com.example.textile.exception;

// Conflit avec l'etat actuel de la ressource
// (ex : numero de commande deja utilise, email client deja pris).
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}