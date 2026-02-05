package cz.dtkacik.backend.feature.room.service;

import cz.dtkacik.backend.common.dto.PageDto;
import cz.dtkacik.backend.feature.room.domain.EquipmentType;
import cz.dtkacik.backend.feature.room.domain.Location;
import cz.dtkacik.backend.feature.room.domain.Room;
import cz.dtkacik.backend.feature.room.dto.CreateRoomDto;
import cz.dtkacik.backend.feature.room.dto.LocationDto;
import cz.dtkacik.backend.feature.room.dto.RoomDto;
import cz.dtkacik.backend.feature.room.dto.UpdateRoomDto;
import cz.dtkacik.backend.feature.room.exception.LocationNotFoundException;
import cz.dtkacik.backend.feature.room.exception.RoomNotFoundException;
import cz.dtkacik.backend.feature.room.mapper.RoomMapper;
import cz.dtkacik.backend.feature.room.repository.LocationRepository;
import cz.dtkacik.backend.feature.room.repository.RoomRepository;
import cz.dtkacik.backend.feature.room.repository.projection.PhotoView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final LocationRepository locationRepository;
    private final RoomMapper roomMapper;

    public RoomServiceImpl(RoomRepository roomRepository,
                           RoomMapper roomMapper,
                           LocationRepository locationRepository) {
        this.roomRepository = roomRepository;
        this.roomMapper = roomMapper;
        this.locationRepository = locationRepository;
    }

    @Override
    @Transactional
    public RoomDto create(CreateRoomDto dto) {

        LocationDto locationDto = dto.location();
        Location location = locationRepository.upsertAndReturn(
                locationDto.country(),
                locationDto.city(),
                locationDto.street(),
                locationDto.streetNumber()
        );
        Room room = roomMapper.toEntity(dto);
        room.setLocation(location);
        Room saved = roomRepository.save(room);
        return roomMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public RoomDto findById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RoomNotFoundException(id));
        return roomMapper.toDto(room);
    }

    @Transactional(readOnly = true)
    public PageDto<RoomDto> findActive(Pageable pageable, List<EquipmentType> equipment) {

        boolean hasEquipmentFilter = equipment != null && !equipment.isEmpty();

        Page<Long> idPage = hasEquipmentFilter
                ? roomRepository.findActiveRoomIdsWithAllEquipment(equipment, equipment.size(), pageable)
                : roomRepository.findActiveRoomIds(pageable);

        List<Room> rooms = idPage.isEmpty()
                ? List.of()
                : roomRepository.findAllWithDetailsByIdIn(idPage.getContent());

        Map<Long, Room> byId = rooms.stream()
                .collect(Collectors.toMap(Room::getId, Function.identity()));

        List<RoomDto> content = idPage.getContent()
                .stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .map(roomMapper::toDto)
                .toList();

        return new PageDto<>(
                content,
                idPage.getTotalElements(),
                pageable.getPageNumber(),
                pageable.getPageSize()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageDto<RoomDto> findAvailable(LocalDateTime from, LocalDateTime to, Integer persons, List<EquipmentType> equipment, Pageable pageable) {
        boolean hasEquipmentFilter = equipment != null && !equipment.isEmpty();
        int requiredEquipmentCount = hasEquipmentFilter ? equipment.size() : 0;

        Page<Long> idPage = hasEquipmentFilter
                ? roomRepository.findAvailableRoomIdsWithPersonsAndAllEquipment(
                from, to, persons, equipment, requiredEquipmentCount, pageable
        )
                : roomRepository.findAvailableRoomIdsWithPersons(from, to, persons, pageable);

        List<Room> rooms = idPage.isEmpty()
                ? List.of()
                : roomRepository.findAllWithDetailsByIdIn(idPage.getContent());

        Map<Long, Room> byId = rooms.stream()
                .collect(Collectors.toMap(Room::getId, Function.identity()));

        List<RoomDto> content = idPage.getContent().stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .map(roomMapper::toDto)
                .toList();

        return new PageDto<>(
                content,
                idPage.getTotalElements(),
                pageable.getPageNumber(),
                pageable.getPageSize()
        );
    }

    @Override
    @Transactional
    public RoomDto update(Long id, UpdateRoomDto dto) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RoomNotFoundException(id));

        applyUpdateDto(room, dto);
        return roomMapper.toDto(room);
    }

    @Override
    @Transactional
    public void changeActivation(Long id, Boolean active) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RoomNotFoundException(id));

        if (active == null) {
            throw new IllegalArgumentException("Room 'active' flag must not be null");
        }

        room.setActive(active);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RoomNotFoundException(id));
        roomRepository.delete(room);
    }


    private void applyUpdateDto(Room room, UpdateRoomDto dto) {

        if (dto.location() != null && dto.location().id() != null) {
            Location loc = locationRepository.findById(dto.location().id())
                    .orElseThrow(() -> new LocationNotFoundException(dto.location().id()));
            room.setLocation(loc);
        }

        if (dto.personCapacity() != null) {
            room.setPersonCapacity(dto.personCapacity());
        }

        if (dto.equipment() != null) {
            room.getEquipment().clear();
            room.getEquipment().addAll(dto.equipment());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> getRoomPhoto(Long roomId) {

        PhotoView photo = roomRepository.findRoomPhoto(roomId)
                .orElseThrow(() -> new RoomNotFoundException(roomId));

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.getContentType()))
                .body(photo.getData());
    }

}

