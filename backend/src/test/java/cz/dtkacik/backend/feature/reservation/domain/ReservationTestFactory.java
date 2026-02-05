package cz.dtkacik.backend.feature.reservation.domain;

import cz.dtkacik.backend.feature.room.domain.Room;

import java.time.LocalDateTime;

public final class ReservationTestFactory {

    private ReservationTestFactory() {
    }

    public static Reservation reservation(
            Long id,
            Room room,
            LocalDateTime from,
            LocalDateTime to
    ) {
        Reservation r = new Reservation();   // protected ctor, stejná package
        r.setId(id);
        r.setRoom(room);
        r.setDateFrom(from);
        r.setDateTo(to);
        return r;
    }
}
