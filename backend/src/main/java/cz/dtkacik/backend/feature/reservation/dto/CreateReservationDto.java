package cz.dtkacik.backend.feature.reservation.dto;

import cz.dtkacik.backend.feature.reservation.validation.ReservationIntervalCarrier;
import cz.dtkacik.backend.feature.reservation.validation.ReservationIntervalValid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@ReservationIntervalValid
public record CreateReservationDto(

        @NotNull(message = "Room ID is required")
        Long roomId,

        @NotNull(message = "Start date is required")
        @FutureOrPresent(message = "Reservation cannot start in the past")
        LocalDateTime dateFrom,

        @NotNull(message = "End date is required")
        LocalDateTime dateTo

) implements ReservationIntervalCarrier {}
