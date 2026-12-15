package br.uneb.lp3.trocaemrede.dto;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;

import org.hibernate.validator.constraints.CompositionType;
import org.hibernate.validator.constraints.ConstraintComposition;
import org.hibernate.validator.constraints.URL;

@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@ConstraintComposition(CompositionType.OR)
@ReportAsSingleViolation
@URL(regexp = "(?i)^https?://[^/\\s]+.*$")
@Pattern(regexp = "/imagens/anuncios/[a-z0-9-]+\\.jpg")
public @interface FotoUrl {
    String message() default "Informe uma URL de foto com http:// ou https:// ou uma foto local do catálogo.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
