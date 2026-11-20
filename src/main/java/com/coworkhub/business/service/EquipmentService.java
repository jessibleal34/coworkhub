package com.coworkhub.business.service;

import java.util.List;
import com.coworkhub.persistence.entity.Equipment;

public interface EquipmentService {

    List<Equipment> findAll();

    Equipment findById(Long id);

    Equipment save(Equipment equipment);

    void delete(Long id);
}
