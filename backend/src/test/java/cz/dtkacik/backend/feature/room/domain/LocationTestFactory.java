package cz.dtkacik.backend.feature.room.domain;

public final class LocationTestFactory {

    private LocationTestFactory() {
    }

    public static Location location(Long id,
                                    String country,
                                    String city,
                                    String street,
                                    String streetNumber) {
        Location l = new Location();
        l.setId(id);
        l.setCountry(country);
        l.setCity(city);
        l.setStreet(street);
        l.setStreetNumber(streetNumber);
        return l;
    }
}

