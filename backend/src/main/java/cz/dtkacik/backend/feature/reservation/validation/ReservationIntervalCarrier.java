package cz.dtkacik.backend.feature.reservation.validation;

import java.time.LocalDateTime;

public interface ReservationIntervalCarrier {

    LocalDateTime dateFrom();
    LocalDateTime dateTo();
}
