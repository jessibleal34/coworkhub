package com.coworkhub.business.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.LocationService;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;


@Service
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;
    
private final RoomRepository roomRepository;

   public LocationServiceImpl(
        LocationRepository locationRepository,
        RoomRepository roomRepository) {
    this.locationRepository = locationRepository;
    this.roomRepository = roomRepository;
}

    @Override
    public List<Location> findAll() {
        return locationRepository.findAll();
    }

    @Override
public Location findById(Long id) {
    return locationRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Location not found with id: " + id)
            );
}

    @Override
    public Location save(Location location) {
        return locationRepository.save(location);
    }

  @Override
public void delete(Long id) {
    Location location = findById(id);

    if (roomRepository.existsByLocation_Id(id)) {
        throw new ResourceAlreadyExistsException(
                "Cannot delete a location that has rooms"
        );
    }

    locationRepository.delete(location);
}
}
