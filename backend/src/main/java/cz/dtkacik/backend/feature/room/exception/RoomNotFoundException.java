package cz.dtkacik.backend.feature.room.exception;

import lombok.Getter;

@Getter
public class RoomNotFoundException extends RuntimeException {

    private final Long roomId;

    public RoomNotFoundException(Long roomId) {
        super("Room with ID " + roomId + " not found.");
        this.roomId = roomId;
    }
}

