
package com.coworkhub.business.impl;

import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.AdditionalServiceService;
import com.coworkhub.persistence.entity.AdditionalService;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AdditionalServiceServiceImpl implements AdditionalServiceService {

    private final AdditionalServiceRepository additionalServiceRepository;
    private final BookingItemRepository bookingItemRepository;

    public AdditionalServiceServiceImpl(
            AdditionalServiceRepository additionalServiceRepository,
            BookingItemRepository bookingItemRepository) {
        this.additionalServiceRepository = additionalServiceRepository;
        this.bookingItemRepository = bookingItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdditionalService> findAll() {
        return additionalServiceRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public AdditionalService findById(Long id) {
        return additionalServiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Additional service not found: " + id));
    }

    @Override
    public AdditionalService save(AdditionalService service) {
        return additionalServiceRepository.save(service);
    }

    @Override
    public void delete(Long id) {
        AdditionalService service = findById(id);

        if (bookingItemRepository.existsByAdditionalService_Id(id)) {
            throw new ResourceAlreadyExistsException(
                    "Cannot delete an additional service used in bookings");
        }

        additionalServiceRepository.delete(service);
    }
}