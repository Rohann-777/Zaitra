package com.example.textile.exception;

// Operation interdite dans le contexte actuel
// (ex : demarrer la couture avant la fin de la coupe).
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }
}