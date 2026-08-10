package com.example.baristajob.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Klasse-niveau constraint voor elk record dat {@link Tijdsblok} implementeert:
 * controleert dat eindUur na startUur ligt. Laat null-waarden ongemoeid —
 * gebruik @NotNull op de velden zelf om verplicht ingevulde uren af te dwingen.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = GeldigeUrenValidator.class)
public @interface GeldigeUren {

    String message() default "Einduur moet na startuur liggen";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
