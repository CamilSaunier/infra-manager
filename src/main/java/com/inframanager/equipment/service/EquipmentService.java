package com.inframanager.equipment.service;

import com.inframanager.equipment.domain.Equipment;
import com.inframanager.equipment.entity.EquipmentEntity;
import com.inframanager.equipment.repository.EquipmentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;

    public EquipmentService(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    public Page<Equipment> getAllEquipment(String search, Pageable pageable) {

        Page<EquipmentEntity> equipmentPage;

        if (search == null || search.isBlank()) {
            equipmentPage = equipmentRepository.findAll(pageable);
        } else {
            equipmentPage = equipmentRepository
                    .findByNameContainingIgnoreCaseOrManufacturerContainingIgnoreCase(
                            search,
                            search,
                            pageable
                    );
        }

        return equipmentPage.map(entity -> Equipment.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getManufacturer(),
                entity.getModel(),
                entity.getIpAddress()
        ));
    }

    public Equipment getEquipmentById(Long id) {
        EquipmentEntity entity = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment not found"
                ));

        return Equipment.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getManufacturer(),
                entity.getModel(),
                entity.getIpAddress()
        );
    }

    public Equipment createEquipment(String name, String manufacturer, String model) {
        if (equipmentRepository.existsByName(name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Equipment name already exists"
            );
        }

        Equipment newEquipment = new Equipment(name, manufacturer, model, null);

        EquipmentEntity entity = new EquipmentEntity();
        entity.setName(newEquipment.getName());
        entity.setManufacturer(newEquipment.getManufacturer());
        entity.setModel(newEquipment.getModel());

        EquipmentEntity savedEntity;
        try {
            savedEntity = equipmentRepository.save(entity);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Equipment name already exists",
                    e
            );
        }
        return Equipment.reconstitute(
                savedEntity.getId(),
                savedEntity.getName(),
                savedEntity.getManufacturer(),
                savedEntity.getModel(),
                savedEntity.getIpAddress()
        );

    }

    public Equipment updateEquipment(Long id, String name, String manufacturer, String model) {
        // 1. Récupérer l'Entity depuis la base
        EquipmentEntity entity = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment not found"
                ));

        // 2. Reconstituer le Domain
        Equipment equipment = Equipment.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getManufacturer(),
                entity.getModel(),
                entity.getIpAddress()
        );

        // 3. Modifier le Domain (les validations métier sont exécutées)
        equipment.setName(name);
        equipment.setManufacturer(manufacturer);
        equipment.setModel(model);

        // 4. Recopier les valeurs validées dans l'Entity
        entity.setName(equipment.getName());
        entity.setManufacturer(equipment.getManufacturer());
        entity.setModel(equipment.getModel());

        // 5. Sauvegarder l'Entity
        EquipmentEntity savedEntity;
        try {
            savedEntity = equipmentRepository.save(entity);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Equipment name already exists",
                    e
            );
        }

        // 6. Retourner le Domain correspondant aux données sauvegardées
        return Equipment.reconstitute(
                savedEntity.getId(),
                savedEntity.getName(),
                savedEntity.getManufacturer(),
                savedEntity.getModel(),
                savedEntity.getIpAddress()
        );
    }

    public void deleteEquipment(Long id) {
        EquipmentEntity equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment not found"
                ));
        equipmentRepository.delete(equipment);
    }
}