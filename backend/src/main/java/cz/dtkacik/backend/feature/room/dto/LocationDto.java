package cz.dtkacik.backend.feature.room.dto;

public record LocationDto(
        Long id,
        String country,
        String city,
        String street,
        String streetNumber
) { }

