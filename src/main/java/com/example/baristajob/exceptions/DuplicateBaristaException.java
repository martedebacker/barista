package com.example.baristajob.exceptions;

public class DuplicateBaristaException extends RuntimeException {
    public DuplicateBaristaException(String message) {
        super(message);
    }
}
