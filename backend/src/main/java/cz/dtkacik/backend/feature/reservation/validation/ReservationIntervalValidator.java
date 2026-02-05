package cz.dtkacik.backend.feature.reservation.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDateTime;

public class ReservationIntervalValidator implements ConstraintValidator<ReservationIntervalValid, ReservationIntervalCarrier> {

    @Override
    public boolean isValid(ReservationIntervalCarrier dto, ConstraintValidatorContext context) {

        if (dto == null) {
            return true;
        }

        LocalDateTime from = dto.dateFrom();
        LocalDateTime to   = dto.dateTo();

        if (from == null || to == null) {
            return true;
        }

        if (to.isAfter(from)) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                        context.getDefaultConstraintMessageTemplate()
                )
                .addPropertyNode("dateTo")
                .addConstraintViolation();

        return false;
    }
}