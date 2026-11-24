
package com.coworkhub.business.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.EquipmentService;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.RoomRepository;

@Service
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final RoomRepository roomRepository;

    public EquipmentServiceImpl(
        EquipmentRepository equipmentRepository,
        RoomRepository roomRepository) {
    this.equipmentRepository = equipmentRepository;
    this.roomRepository = roomRepository;
}

    @Override
    public List<Equipment> findAll() {
        return equipmentRepository.findAll();
    }

    @Override
    public Equipment findById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Equipment not found with id: " + id));
    }

    @Override
    public Equipment save(Equipment equipment) {
        return equipmentRepository.save(equipment);
    }

    @Override
public void delete(Long id) {
    Equipment equipment = findById(id);

    if (roomRepository.existsByEquipment_Id(id)) {
        throw new ResourceAlreadyExistsException(
                "Cannot delete equipment assigned to rooms"
        );
    }

    equipmentRepository.delete(equipment);
}
}

