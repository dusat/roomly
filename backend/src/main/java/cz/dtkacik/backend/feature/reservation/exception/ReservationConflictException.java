package cz.dtkacik.backend.feature.reservation.exception;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ReservationConflictException extends RuntimeException {

    private final Long roomId;
    private final LocalDateTime from;
    private final LocalDateTime to;

    public ReservationConflictException(Long roomId,
                                        LocalDateTime from,
                                        LocalDateTime to) {
        super(buildMessage(roomId, from, to));
        this.roomId = roomId;
        this.from = from;
        this.to = to;
    }

    public ReservationConflictException(Long roomId,
                                        LocalDateTime from,
                                        LocalDateTime to,
                                        Throwable cause) {
        super(buildMessage(roomId, from, to), cause);
        this.roomId = roomId;
        this.from = from;
        this.to = to;
    }

    private static String buildMessage(Long roomId,
                                       LocalDateTime from,
                                       LocalDateTime to) {
        return "Reservation conflict: room " + roomId +
                " already reserved in interval [" + from + ", " + to + "]";
    }
}
