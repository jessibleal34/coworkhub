package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Location;

public class LocationMapper {

    private LocationMapper() {
    }

    public static Location toEntity(LocationRequest request) {

        Location location = new Location();

        location.setName(request.name());
        location.setCity(request.city());
        location.setAddress(request.address());
        location.setOpeningTime(request.openingTime());
        location.setClosingTime(request.closingTime());

        return location;
    }

    public static LocationResponse toResponse(Location location) {

        return new LocationResponse(
                location.getId(),
                location.getName(),
                location.getCity(),
                location.getAddress(),
                location.getOpeningTime(),
                location.getClosingTime()
        );
    }
}
