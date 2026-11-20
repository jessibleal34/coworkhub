
package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Equipment;

public class EquipmentMapper {

    private EquipmentMapper() {
    }

    public static Equipment toEntity(EquipmentRequest request) {
        Equipment equipment = new Equipment();
        equipment.setName(request.name());

        return equipment;
    }

    public static EquipmentResponse toResponse(Equipment equipment) {
        return new EquipmentResponse(
                equipment.getId(),
                equipment.getName()
        );
    }
}

