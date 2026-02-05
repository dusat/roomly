package cz.dtkacik.backend.feature.room.mapper;

import cz.dtkacik.backend.feature.room.domain.Location;
import cz.dtkacik.backend.feature.room.domain.Room;
import cz.dtkacik.backend.feature.room.dto.CreateRoomDto;
import cz.dtkacik.backend.feature.room.dto.LocationDto;
import cz.dtkacik.backend.feature.room.dto.RoomDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "photoAsset", ignore = true)
    Room toEntity(CreateRoomDto dto);

    Location toEntity(LocationDto dto);
    LocationDto toDto(Location entity);

    @Mapping(target = "photoUrl", expression = "java(photoUrl(entity.getId()))")
    RoomDto toDto(Room entity);

    default String photoUrl(Long roomId) {
        if (roomId == null) return null;
        return "/api/v1/rooms/" + roomId + "/photo";
    }
}