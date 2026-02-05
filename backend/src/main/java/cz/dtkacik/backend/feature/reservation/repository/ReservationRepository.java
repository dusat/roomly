package cz.dtkacik.backend.feature.reservation.repository;

import cz.dtkacik.backend.feature.reservation.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query(value = """
        select exists(
            select 1
            from reservation r
            where r.room_id = :roomId
              and (:reservationId is null or r.id <> :reservationId)
              and r.date_from < :newDateTo
              and r.date_to   > :newDateFrom
        )
        """,
            nativeQuery = true)
    boolean existsOverlappingReservation(
            @Param("roomId") Long roomId,
            @Param("newDateFrom") LocalDateTime from,
            @Param("newDateTo") LocalDateTime to,
            @Param("reservationId") Long selfId);
}

