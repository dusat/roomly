package cz.dtkacik.backend.feature.room.service;

import cz.dtkacik.backend.common.dto.PageDto;
import cz.dtkacik.backend.feature.room.domain.EquipmentType;
import cz.dtkacik.backend.feature.room.dto.CreateRoomDto;
import cz.dtkacik.backend.feature.room.dto.RoomDto;
import cz.dtkacik.backend.feature.room.dto.UpdateRoomDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;

public interface RoomService {
    RoomDto create(CreateRoomDto dto);
    RoomDto findById(Long id);
    PageDto<RoomDto> findActive(Pageable pageable, List<EquipmentType> equipment);
    RoomDto update(Long id, UpdateRoomDto dto);
    void changeActivation(Long id, Boolean active);
    void delete(Long id);
    PageDto<RoomDto> findAvailable(LocalDateTime from, LocalDateTime to, Integer persons, List<EquipmentType> equipment, Pageable pageable);
    ResponseEntity<byte[]> getRoomPhoto(Long roomId);
}

