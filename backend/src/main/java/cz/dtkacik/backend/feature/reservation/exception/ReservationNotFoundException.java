package cz.dtkacik.backend.feature.reservation.exception;

import lombok.Getter;

@Getter
public class ReservationNotFoundException extends RuntimeException {

    private final Long id;

    public ReservationNotFoundException(Long id) {
        super("Reservation with ID " + id + " not found.");
        this.id = id;
    }
}
