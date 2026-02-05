package cz.dtkacik.backend.feature.reservation.service;

import cz.dtkacik.backend.feature.reservation.domain.Reservation;
import cz.dtkacik.backend.feature.reservation.dto.CreateReservationDto;
import cz.dtkacik.backend.feature.reservation.dto.ReservationDto;
import cz.dtkacik.backend.feature.reservation.dto.UpdateReservationDto;
import cz.dtkacik.backend.feature.reservation.exception.ReservationConflictException;
import cz.dtkacik.backend.feature.reservation.exception.ReservationNotFoundException;
import cz.dtkacik.backend.feature.reservation.mapper.ReservationMapper;
import cz.dtkacik.backend.feature.reservation.repository.ReservationRepository;
import cz.dtkacik.backend.feature.room.domain.Room;
import cz.dtkacik.backend.feature.room.exception.RoomNotFoundException;
import cz.dtkacik.backend.feature.room.repository.RoomRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.postgresql.util.PSQLException;

import java.time.LocalDateTime;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final RoomRepository roomRepository;

    public ReservationServiceImpl(
            ReservationRepository reservationRepository,
            ReservationMapper reservationMapper,
            RoomRepository roomRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional
    public ReservationDto create(CreateReservationDto dto) {
        checkNoOverlap(dto.roomId(), dto.dateFrom(), dto.dateTo(), null);

        Room room = roomRepository.findById(dto.roomId())
                .orElseThrow(() -> new RoomNotFoundException(dto.roomId()));

        Reservation reservation = reservationMapper.toEntity(dto, room);

        try {
            Reservation saved = reservationRepository.saveAndFlush(reservation);
            return reservationMapper.toDto(saved);

        } catch (DataIntegrityViolationException ex) {
            if (isReservationOverlapConstraint(ex)) {
                throw new ReservationConflictException(dto.roomId(), dto.dateFrom(), dto.dateTo(), ex);
            }
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationDto findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        return reservationMapper.toDto(reservation);
    }

    @Override
    @Transactional
    public ReservationDto update(Long id, UpdateReservationDto dto) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        if (!reservation.getRoom().getId().equals(dto.roomId())) {
            throw new ReservationConflictException(
                    dto.roomId(),
                    dto.dateFrom(),
                    dto.dateTo(),
                    new IllegalStateException("Reservation cannot change room"));
        }

        checkNoOverlap(dto.roomId(), dto.dateFrom(), dto.dateTo(), id);

        reservation.setDateFrom(dto.dateFrom());
        reservation.setDateTo(dto.dateTo());

        try {
            Reservation saved = reservationRepository.saveAndFlush(reservation);
            return reservationMapper.toDto(saved);

        } catch (DataIntegrityViolationException ex) {
            if (isReservationOverlapConstraint(ex)) {
                throw new ReservationConflictException(dto.roomId(), dto.dateFrom(), dto.dateTo(), ex);
            }
            throw ex;
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        reservationRepository.delete(reservation);
    }

    private void checkNoOverlap(Long roomId,
                                LocalDateTime from,
                                LocalDateTime to,
                                Long selfId) {
        boolean conflict = reservationRepository
                .existsOverlappingReservation(roomId, from, to, selfId);

        if (conflict) {
            throw new ReservationConflictException(roomId, from, to);
        }
    }

    private boolean isReservationOverlapConstraint(DataIntegrityViolationException ex) {
        Throwable root = ex.getMostSpecificCause();

        if (root instanceof PSQLException psqlEx && psqlEx.getServerErrorMessage() != null) {
            String constraint = psqlEx.getServerErrorMessage().getConstraint();
            return "reservation_no_overlap".equals(constraint);
        }
        return false;
    }

}

