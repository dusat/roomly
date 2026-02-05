package cz.dtkacik.backend.feature.reservation.mapper;

import cz.dtkacik.backend.feature.reservation.domain.Reservation;
import cz.dtkacik.backend.feature.reservation.dto.CreateReservationDto;
import cz.dtkacik.backend.feature.reservation.dto.ReservationDto;
import cz.dtkacik.backend.feature.room.domain.Room;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(target = "roomId", source = "room.id")
    ReservationDto toDto(Reservation reservation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "room", source = "room")
    Reservation toEntity(CreateReservationDto dto, Room room);
}

