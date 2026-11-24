

package com.coworkhub.business.service;

import com.coworkhub.persistence.entity.AdditionalService;

import java.util.List;

public interface AdditionalServiceService {

    List<AdditionalService> findAll();

    AdditionalService findById(Long id);

    AdditionalService save(AdditionalService service);

    void delete(Long id);
}
