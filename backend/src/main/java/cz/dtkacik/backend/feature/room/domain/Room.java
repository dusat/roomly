package cz.dtkacik.backend.feature.room.domain;

import cz.dtkacik.backend.feature.reservation.domain.Reservation;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.Hibernate;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "room")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "room_seq")
    @SequenceGenerator(
            name = "room_seq",
            sequenceName = "room_seq",
            allocationSize = 50
    )
    @ToString.Include
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "active", nullable = false)
    @ToString.Include
    private Boolean active;

    @Column(name = "person_capacity", nullable = false)
    @ToString.Include
    private Integer personCapacity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @Enumerated(EnumType.STRING)
    @Column(name = "building_type", nullable = false)
    private BuildingType buildingType;

    @Column(name = "floor", nullable = false)
    private int floor;

    @Column(name = "has_elevator", nullable = false)
    private Boolean hasElevator;

    @Column(name = "air_conditioned", nullable = false)
    private Boolean airConditioned;

    @Column(name = "wheelchair_accessible", nullable = false)
    private Boolean wheelChairAccessible;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "photo_asset_id", nullable = false, unique = true)
    private PhotoAsset photoAsset;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "room_equipment",
            joinColumns = @JoinColumn(name = "room_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "equipment")
    private Set<EquipmentType> equipment = new HashSet<>();

    @OneToMany(mappedBy = "room",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true)
    private Set<Reservation> reservations = new HashSet<>();

    public Room(Location location,
                Boolean active,
                Integer personCapacity,
                Set<EquipmentType> equipment) {
        this.location = location;
        this.active = active;
        this.personCapacity = personCapacity;
        this.equipment = equipment;
    }

    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
        reservation.setRoom(this);
    }

    public void removeReservation(Reservation reservation) {
        reservations.remove(reservation);
        reservation.setRoom(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Room other = (Room) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

