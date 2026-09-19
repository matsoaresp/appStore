package com.unifil.appstore.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    private static final Pattern LETRA_MAIUSCULA = Pattern.compile("[A-Z]");
    private static final Pattern LETRA_MINUSCULA = Pattern.compile("[a-z]");
    private static final Pattern NUMERO = Pattern.compile("[0-9]");
    private static final Pattern CARACTERE_ESPECIAL = Pattern.compile("[^A-Za-z0-9]");
    private static final int TAMANHO_MINIMO = 8;

    @Override
    public boolean isValid(String senha, ConstraintValidatorContext context) {
        if (senha == null || senha.isBlank()) {
            return false;
        }

        return senha.length() >= TAMANHO_MINIMO
                && LETRA_MAIUSCULA.matcher(senha).find()
                && LETRA_MINUSCULA.matcher(senha).find()
                && NUMERO.matcher(senha).find()
                && CARACTERE_ESPECIAL.matcher(senha).find();
    }
}
