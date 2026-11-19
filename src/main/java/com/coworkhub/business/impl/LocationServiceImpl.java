package com.coworkhub.business.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.LocationService;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.repository.LocationRepository;


@Service
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;

    public LocationServiceImpl(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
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
        locationRepository.deleteById(id);
    }
}
