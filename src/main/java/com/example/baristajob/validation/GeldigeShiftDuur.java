package com.example.baristajob.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = GeldigeShiftDuurValidator.class)
public @interface GeldigeShiftDuur {

    int minUren() default 2;

    int maxUren() default 8;

    String message() default "Shift moet tussen {minUren} en {maxUren} uur duren";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}