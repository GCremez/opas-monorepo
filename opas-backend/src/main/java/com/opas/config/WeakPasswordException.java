package com.opas.config;

/** The chosen password is too common or has appeared in a known data breach. */
public class WeakPasswordException extends RuntimeException {
    public WeakPasswordException() {
        super("Choose a less common password");
    }
}
