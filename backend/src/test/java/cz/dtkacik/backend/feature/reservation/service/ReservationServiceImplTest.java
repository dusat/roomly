package cz.dtkacik.backend.feature.reservation.service;

import cz.dtkacik.backend.feature.reservation.domain.Reservation;
import cz.dtkacik.backend.feature.reservation.domain.ReservationTestFactory;
import cz.dtkacik.backend.feature.reservation.dto.CreateReservationDto;
import cz.dtkacik.backend.feature.reservation.dto.ReservationDto;
import cz.dtkacik.backend.feature.reservation.exception.ReservationNotFoundException;
import cz.dtkacik.backend.feature.reservation.mapper.ReservationMapper;
import cz.dtkacik.backend.feature.reservation.repository.ReservationRepository;
import cz.dtkacik.backend.feature.room.domain.Room;
import cz.dtkacik.backend.feature.room.domain.RoomTestFactory;
import cz.dtkacik.backend.feature.room.exception.RoomNotFoundException;
import cz.dtkacik.backend.feature.room.repository.RoomRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ReservationMapper reservationMapper;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    @Nested
    class CreateTests {

        @Test
        void whenNoConflictAndRoomExists_returnsReservationDto() {
            Long roomId = 1L;
            LocalDateTime from = LocalDateTime.of(2025, 1, 1, 10, 0);
            LocalDateTime to   = LocalDateTime.of(2025, 1, 1, 12, 0);

            CreateReservationDto dto = new CreateReservationDto(
                    roomId,
                    from,
                    to
            );

            Room room = RoomTestFactory.room(roomId);

            Reservation reservationToSave = ReservationTestFactory.reservation(
                    null, room, from, to
            );

            Reservation savedReservation = ReservationTestFactory.reservation(
                    100L, room, from, to
            );

            ReservationDto expectedDto = new ReservationDto(
                    100L,
                    roomId,
                    from,
                    to
            );

            when(reservationRepository.existsOverlappingReservation(roomId, from, to, null))
                    .thenReturn(false);

            when(roomRepository.findById(roomId))
                    .thenReturn(Optional.of(room));

            when(reservationMapper.toEntity(dto, room))
                    .thenReturn(reservationToSave);

            when(reservationRepository.saveAndFlush(reservationToSave))
                    .thenReturn(savedReservation);

            when(reservationMapper.toDto(savedReservation))
                    .thenReturn(expectedDto);

            ReservationDto result = reservationService.create(dto);

            assertNotNull(result);
            assertEquals(expectedDto.id(), result.id());
            assertEquals(expectedDto.roomId(), result.roomId());
            assertEquals(expectedDto.dateFrom(), result.dateFrom());
            assertEquals(expectedDto.dateTo(), result.dateTo());

            verify(reservationRepository).existsOverlappingReservation(roomId, from, to, null);
            verify(roomRepository).findById(roomId);
            verify(reservationMapper).toEntity(dto, room);
            verify(reservationRepository).saveAndFlush(reservationToSave);
            verify(reservationMapper).toDto(savedReservation);

            verifyNoMoreInteractions(reservationRepository, roomRepository, reservationMapper);
        }

        @Test
        void whenRoomDoesNotExist_throwsRoomNotFoundException() {
            Long roomId = 1L;
            LocalDateTime from = LocalDateTime.of(2025, 1, 1, 10, 0);
            LocalDateTime to   = LocalDateTime.of(2025, 1, 1, 12, 0);

            CreateReservationDto dto = new CreateReservationDto(
                    roomId,
                    from,
                    to
            );

            when(reservationRepository.existsOverlappingReservation(roomId, from, to, null))
                    .thenReturn(false);

            when(roomRepository.findById(roomId))
                    .thenReturn(Optional.empty());

            assertThrows(RoomNotFoundException.class,
                    () -> reservationService.create(dto)
            );

            InOrder inOrder = inOrder(reservationRepository, roomRepository);
            inOrder.verify(reservationRepository)
                    .existsOverlappingReservation(roomId, from, to, null);
            inOrder.verify(roomRepository).findById(roomId);

            verifyNoMoreInteractions(reservationRepository);
            verifyNoInteractions(reservationMapper);
        }
    }

    @Nested
    class FindByIdTests {

        @Test
        void whenReservationExists_returnsReservationDto() {
            Long reservationId = 100L;
            Long roomId = 1L;
            LocalDateTime from = LocalDateTime.of(2025, 1, 1, 10, 0);
            LocalDateTime to   = LocalDateTime.of(2025, 1, 1, 12, 0);

            Room room = RoomTestFactory.room(roomId);

            Reservation reservation = ReservationTestFactory.reservation(
                    reservationId,
                    room,
                    from,
                    to
            );

            ReservationDto expectedDto = new ReservationDto(
                    reservationId,
                    roomId,
                    from,
                    to
            );

            when(reservationRepository.findById(reservationId))
                    .thenReturn(Optional.of(reservation));

            when(reservationMapper.toDto(reservation))
                    .thenReturn(expectedDto);

            ReservationDto result = reservationService.findById(reservationId);

            assertNotNull(result);
            assertEquals(expectedDto.id(), result.id());
            assertEquals(expectedDto.roomId(), result.roomId());
            assertEquals(expectedDto.dateFrom(), result.dateFrom());
            assertEquals(expectedDto.dateTo(), result.dateTo());

            verify(reservationRepository).findById(reservationId);
            verify(reservationMapper).toDto(reservation);
            verifyNoMoreInteractions(reservationRepository, reservationMapper);
            verifyNoInteractions(roomRepository);
        }

        @Test
        void whenReservationDoesNotExist_throwsReservationNotFoundException() {
            Long reservationId = 999L;

            when(reservationRepository.findById(reservationId))
                    .thenReturn(Optional.empty());

            assertThrows(ReservationNotFoundException.class,
                    () -> reservationService.findById(reservationId)
            );

            verify(reservationRepository).findById(reservationId);
            verifyNoMoreInteractions(reservationRepository);
            verifyNoInteractions(reservationMapper, roomRepository);
        }
    }
}
