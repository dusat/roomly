package cz.dtkacik.backend.feature.room.domain;

import java.util.HashSet;
import java.util.Set;

public final class RoomTestFactory {

    private RoomTestFactory() {}

    public static Room room(Long id) {
        Room r = new Room();
        r.setId(id);
        return r;
    }

    public static Room room(Long id,
                            Boolean active,
                            Integer personCapacity,
                            Set<EquipmentType> equipment) {

        Room r = new Room();
        r.setId(id);
        r.setActive(active);
        r.setPersonCapacity(personCapacity);
        r.setEquipment(new HashSet<>(equipment));

        return r;
    }
}