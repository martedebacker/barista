package com.example.baristajob.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;
import java.time.Period;

public class LeeftijdTussenValidator implements ConstraintValidator<LeeftijdTussen, LocalDate> {

    private int min;
    private int max;

    @Override
    public void initialize(LeeftijdTussen constraintAnnotation) {
        this.min = constraintAnnotation.min();
        this.max = constraintAnnotation.max();
    }

    @Override
    public boolean isValid(LocalDate geboortedatum, ConstraintValidatorContext context) {
        if (geboortedatum == null) {
            return true;
        }
        int leeftijd = Period.between(geboortedatum, LocalDate.now()).getYears();
        return leeftijd >= min && leeftijd <= max;
    }
}