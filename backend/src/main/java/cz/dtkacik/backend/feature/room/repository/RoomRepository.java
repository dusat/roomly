package cz.dtkacik.backend.feature.room.repository;

import cz.dtkacik.backend.feature.room.domain.EquipmentType;
import cz.dtkacik.backend.feature.room.domain.Room;
import cz.dtkacik.backend.feature.room.repository.projection.PhotoView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    @Query("select r.id from Room r where r.active = true")
    Page<Long> findActiveRoomIds(Pageable pageable);

    @Query("""
           select distinct r
           from Room r
           left join fetch r.location l
           left join fetch r.equipment e
           left join fetch r.reservations res
           where r.id in :ids
           """)
    List<Room> findAllWithDetailsByIdIn(@Param("ids") List<Long> ids);

    @Query(
            value = """
            select r.id
            from Room r
            join r.equipment e
            where r.active = true
              and e in :equipment
            group by r.id
            having count(distinct e) = :equipmentCount
            """,
            countQuery = """
            select count(r.id)
            from Room r
            where r.active = true
              and r.id in (
                select r2.id
                from Room r2
                join r2.equipment e2
                where r2.active = true
                  and e2 in :equipment
                group by r2.id
                having count(distinct e2) = :equipmentCount
              )
            """
    )
    Page<Long> findActiveRoomIdsWithAllEquipment(
            @Param("equipment") List<EquipmentType> equipment,
            @Param("equipmentCount") long equipmentCount,
            Pageable pageable
    );

    @Query("""
    select r.id
    from Room r
    where r.active = true
      and r.personCapacity >= :persons
      and not exists (
        select 1
        from Reservation res
        where res.room = r
          and res.dateFrom < :to
          and res.dateTo > :from
      )
    """)
    Page<Long> findAvailableRoomIdsWithPersons(@Param("from") LocalDateTime from,
                                               @Param("to") LocalDateTime to,
                                               @Param("persons") Integer persons,
                                               Pageable pageable);

    @Query(value = """
        select pa.content_type as contentType,
               pa.data         as data
        from room r
        join photo_asset pa on pa.id = r.photo_asset_id
        where r.id = :roomId
        """, nativeQuery = true)
    Optional<PhotoView> findRoomPhoto(@Param("roomId") Long roomId);

    @Query(
            value = """
        select r.id
        from Room r
        join r.equipment e
        where r.active = true
          and r.personCapacity >= :persons
          and not exists (
            select 1
            from Reservation res
            where res.room = r
              and res.dateFrom < :to
              and res.dateTo > :from
          )
          and e in :equipment
        group by r.id
        having count(distinct e) = :equipmentCount
        """,
            countQuery = """
        select count(r.id)
        from Room r
        where r.active = true
          and r.personCapacity >= :persons
          and not exists (
            select 1
            from Reservation res
            where res.room = r
              and res.dateFrom < :to
              and res.dateTo > :from
          )
          and r.id in (
            select r2.id
            from Room r2
            join r2.equipment e2
            where r2.active = true
              and r2.personCapacity >= :persons
              and not exists (
                select 1
                from Reservation res2
                where res2.room = r2
                  and res2.dateFrom < :to
                  and res2.dateTo > :from
              )
              and e2 in :equipment
            group by r2.id
            having count(distinct e2) = :equipmentCount
          )
        """
    )
    Page<Long> findAvailableRoomIdsWithPersonsAndAllEquipment(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("persons") Integer persons,
            @Param("equipment") List<EquipmentType> equipment,
            @Param("equipmentCount") long equipmentCount,
            Pageable pageable
    );
}


