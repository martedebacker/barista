package com.example.baristajob.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Duration;

public class GeldigeShiftDuurValidator implements ConstraintValidator<GeldigeShiftDuur, Tijdsblok> {

    private int minUren;
    private int maxUren;

    @Override
    public void initialize(GeldigeShiftDuur constraintAnnotation) {
        this.minUren = constraintAnnotation.minUren();
        this.maxUren = constraintAnnotation.maxUren();
    }

    @Override
    public boolean isValid(Tijdsblok tijdsblok, ConstraintValidatorContext context) {
        if (tijdsblok == null || tijdsblok.startUur() == null || tijdsblok.eindUur() == null) {
            return true;
        }
        long minuten = Duration.between(tijdsblok.startUur(), tijdsblok.eindUur()).toMinutes();
        return minuten >= minUren * 60L && minuten <= maxUren * 60L;
    }
}