package cz.dtkacik.backend.feature.room.dto;

import cz.dtkacik.backend.feature.room.domain.BuildingType;
import cz.dtkacik.backend.feature.room.domain.EquipmentType;

import java.util.Set;

public record CreateRoomDto(
        LocationDto location,
        Boolean active,
        Integer personCapacity,
        Set<EquipmentType> equipment,
        BuildingType buildingType,
        String photoUrl,
        Integer floor,
        Boolean hasElevator,
        Boolean airConditioned,
        Boolean wheelChairAccessible
) {}
