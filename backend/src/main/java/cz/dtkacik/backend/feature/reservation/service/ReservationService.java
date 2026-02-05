package cz.dtkacik.backend.feature.reservation.service;

import cz.dtkacik.backend.feature.reservation.dto.CreateReservationDto;
import cz.dtkacik.backend.feature.reservation.dto.ReservationDto;
import cz.dtkacik.backend.feature.reservation.dto.UpdateReservationDto;

public interface ReservationService {
    ReservationDto create(CreateReservationDto createReservationDto);
    ReservationDto findById(Long id);
    ReservationDto update(Long id, UpdateReservationDto dto);
    void delete(Long id);
}

