package com.example.baristajob.exceptions;

public class BaristaNotFoundException extends RuntimeException {
    public BaristaNotFoundException(Long id) {
        super("Vind barista met %s niet".formatted(id));
    }
}
