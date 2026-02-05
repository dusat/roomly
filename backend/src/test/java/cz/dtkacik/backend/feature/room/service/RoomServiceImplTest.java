package cz.dtkacik.backend.feature.room.service;

import cz.dtkacik.backend.feature.reservation.dto.ReservationDto;
import cz.dtkacik.backend.feature.reservation.repository.ReservationRepository;
import cz.dtkacik.backend.feature.room.domain.*;
import cz.dtkacik.backend.feature.room.dto.CreateRoomDto;
import cz.dtkacik.backend.feature.room.dto.LocationDto;
import cz.dtkacik.backend.feature.room.dto.RoomDto;
import cz.dtkacik.backend.feature.room.exception.RoomNotFoundException;
import cz.dtkacik.backend.feature.room.mapper.RoomMapper;
import cz.dtkacik.backend.feature.room.repository.LocationRepository;
import cz.dtkacik.backend.feature.room.repository.RoomRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceImplTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RoomMapper roomMapper;

    @InjectMocks
    private RoomServiceImpl roomService;

    @Nested
    class CreateTests {

        @Test
        void whenCreateCalled_persistsRoomWithLocationAndReturnsDto() {
            LocationDto locationDto = new LocationDto(
                    null,
                    "Czechia",
                    "Prague",
                    "Main Street",
                    "1A"
            );

            CreateRoomDto dto = new CreateRoomDto(
                    locationDto,
                    true,
                    4,
                    Set.of(EquipmentType.TV, EquipmentType.FRIDGE),
                    BuildingType.FAMILY_HOUSE,
                    null,
                    4,
                    false,
                    false,
                    false
            );

            Location persistedLocation = LocationTestFactory.location(
                    10L,
                    locationDto.country(),
                    locationDto.city(),
                    locationDto.street(),
                    locationDto.streetNumber()
            );

            Room roomToSave = RoomTestFactory.room(
                    null,
                    true,
                    4,
                    Set.of(EquipmentType.TV, EquipmentType.FRIDGE)
            );

            Room savedRoom = RoomTestFactory.room(
                    100L,
                    true,
                    4,
                    Set.of(EquipmentType.TV, EquipmentType.FRIDGE)
            );
            savedRoom.setLocation(persistedLocation);

            RoomDto expectedDto = new RoomDto(
                    100L,
                    true,
                    new LocationDto(
                            persistedLocation.getId(),
                            persistedLocation.getCountry(),
                            persistedLocation.getCity(),
                            persistedLocation.getStreet(),
                            persistedLocation.getStreetNumber()
                    ),
                    4,
                    Set.of(EquipmentType.TV, EquipmentType.FRIDGE),
                    Set.<ReservationDto>of(),
                    null,
                    BuildingType.FAMILY_HOUSE,
                    4,
                    false,
                    false,
                    false
            );

            when(locationRepository.upsertAndReturn(
                    locationDto.country(),
                    locationDto.city(),
                    locationDto.street(),
                    locationDto.streetNumber()
            )).thenReturn(persistedLocation);
            when(roomMapper.toEntity(dto)).thenReturn(roomToSave);
            when(roomRepository.save(any(Room.class))).thenReturn(savedRoom);
            when(roomMapper.toDto(savedRoom)).thenReturn(expectedDto);

            RoomDto result = roomService.create(dto);

            assertNotNull(result);
            assertEquals(expectedDto.id(), result.id());
            assertEquals(expectedDto.active(), result.active());
            assertEquals(expectedDto.personCapacity(), result.personCapacity());
            assertEquals(expectedDto.location().city(), result.location().city());
            assertEquals(expectedDto.equipment(), result.equipment());

            verify(locationRepository).upsertAndReturn(
                    locationDto.country(),
                    locationDto.city(),
                    locationDto.street(),
                    locationDto.streetNumber()
            );
            verify(roomMapper).toEntity(dto);

            ArgumentCaptor<Room> roomCaptor = ArgumentCaptor.forClass(Room.class);
            verify(roomRepository).save(roomCaptor.capture());
            Room capturedRoom = roomCaptor.getValue();
            assertSame(persistedLocation, capturedRoom.getLocation());

            verify(roomMapper).toDto(savedRoom);

            verifyNoInteractions(reservationRepository);

            verifyNoMoreInteractions(roomRepository, locationRepository, roomMapper);
        }
    }

    @Nested
    class DeleteTests {

        @Test
        void whenRoomExists_deletesRoom() {
            Long roomId = 10L;
            Room room = RoomTestFactory.room(roomId);

            when(roomRepository.findById(roomId))
                    .thenReturn(java.util.Optional.of(room));

            roomService.delete(roomId);

            verify(roomRepository).findById(roomId);
            verify(roomRepository).delete(room);

            verifyNoInteractions(reservationRepository);
            verifyNoMoreInteractions(roomRepository);
        }

        @Test
        void whenRoomDoesNotExist_throwsRoomNotFoundExceptionAndDoesNotDelete() {
            Long roomId = 999L;

            when(roomRepository.findById(roomId))
                    .thenReturn(java.util.Optional.empty());

            assertThrows(RoomNotFoundException.class,
                    () -> roomService.delete(roomId)
            );

            verify(roomRepository).findById(roomId);
            verify(roomRepository, never()).delete(any(Room.class));

            verifyNoInteractions(reservationRepository);
            verifyNoMoreInteractions(roomRepository);
        }
    }
}