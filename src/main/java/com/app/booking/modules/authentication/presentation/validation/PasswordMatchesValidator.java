package com.app.booking.modules.authentication.presentation.validation;

import com.app.booking.modules.authentication.presentation.dto.PasswordConfirmation;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, PasswordConfirmation> {
    @Override
    public boolean isValid(PasswordConfirmation request, ConstraintValidatorContext context) {
        if (request == null || request.newPassword() == null || request.confirmPassword() == null) {
            return true;
        }

        return request.newPassword().equals(request.confirmPassword());
    }
}
