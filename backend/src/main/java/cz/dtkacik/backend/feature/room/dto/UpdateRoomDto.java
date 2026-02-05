package cz.dtkacik.backend.feature.room.dto;

import cz.dtkacik.backend.feature.reservation.dto.ReservationDto;
import cz.dtkacik.backend.feature.room.domain.BuildingType;
import cz.dtkacik.backend.feature.room.domain.EquipmentType;

import java.util.Set;

public record UpdateRoomDto(
        Boolean active,
        LocationDto location,
        Integer personCapacity,
        Set<EquipmentType> equipment,
        Set<ReservationDto> reservations,
        BuildingType buildingType,
        Integer floor,
        Boolean hasElevator,
        Boolean airConditioned,
        Boolean wheelChairAccessible
) {}

