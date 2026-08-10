package com.example.baristajob.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class GeldigeUrenValidator implements ConstraintValidator<GeldigeUren, Tijdsblok> {

    @Override
    public boolean isValid(Tijdsblok tijdsblok, ConstraintValidatorContext context) {
        if (tijdsblok == null || tijdsblok.startUur() == null || tijdsblok.eindUur() == null) {
            return true;
        }
        return tijdsblok.eindUur().isAfter(tijdsblok.startUur());
    }
}
