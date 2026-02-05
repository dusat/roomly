package cz.dtkacik.backend.feature.room.repository;

import cz.dtkacik.backend.feature.room.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
        INSERT INTO location (country, city, street, street_number)
        VALUES (:country, :city, :street, :streetNumber)
        ON CONFLICT (country, city, street, street_number)
        DO UPDATE SET
            country = EXCLUDED.country,
            city    = EXCLUDED.city,
            street  = EXCLUDED.street,
            street_number = EXCLUDED.street_number
        RETURNING *
        """, nativeQuery = true)
    Location upsertAndReturn(
            @Param("country") String country,
            @Param("city") String city,
            @Param("street") String street,
            @Param("streetNumber") String streetNumber
    );

    Optional<Location> findByCountryAndCityAndStreetAndStreetNumber(
            String country,
            String city,
            String street,
            String streetNumber
    );

}

