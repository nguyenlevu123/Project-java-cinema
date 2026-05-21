package com.re.bookmanagement.validation;

import com.re.bookmanagement.model.dto.RegisterForm;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, RegisterForm> {
    @Override
    public boolean isValid(RegisterForm value, ConstraintValidatorContext context) {
        if (value == null) return true;
        String p1 = value.getPassword();
        String p2 = value.getConfirmPassword();
        if (p1 == null || p2 == null) return true; 

        boolean ok = p1.equals(p2);
        if (!ok) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("confirmPassword")
                    .addConstraintViolation();
        }
        return ok;
    }
}

