package cz.dtkacik.backend.feature.room.exception;

import lombok.Getter;

@Getter
public class LocationNotFoundException extends RuntimeException {

    private final Long locationId;

    public LocationNotFoundException(Long locationId) {
        super("Location with ID " + locationId + " not found.");
        this.locationId = locationId;
    }
}