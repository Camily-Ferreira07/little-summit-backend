package br.com.littlesummit.backend.service;

import br.com.littlesummit.backend.dto.MaterialRequestDTO;
import br.com.littlesummit.backend.dto.MaterialResponseDTO;
import br.com.littlesummit.backend.exception.ConflictException;
import br.com.littlesummit.backend.exception.ResourceNotFoundException;
import br.com.littlesummit.backend.model.Material;
import br.com.littlesummit.backend.repository.MaterialRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;

    @Transactional(readOnly = true)
    public List<MaterialResponseDTO> findAll() {
        return materialRepository.findAllByOrderByNameAsc().stream()
                .map(MaterialResponseDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialResponseDTO> findLowStock() {
        return materialRepository.findLowStockMaterials().stream()
                .map(MaterialResponseDTO::from)
                .toList();
    }

    @Transactional
    public MaterialResponseDTO create(MaterialRequestDTO request) {
        String normalizedName = request.name().trim();
        if (materialRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Já existe um insumo com o nome '" + normalizedName + "'.");
        }

        Material material = Material.builder()
                .name(normalizedName)
                .unit(request.unit().trim())
                .currentQuantity(request.currentQuantity() != null ? request.currentQuantity() : BigDecimal.ZERO)
                .minimumQuantity(request.minimumQuantity() != null ? request.minimumQuantity() : BigDecimal.ZERO)
                .build();

        return MaterialResponseDTO.from(materialRepository.save(material));
    }

    @Transactional
    public MaterialResponseDTO update(Long id, MaterialRequestDTO request) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insumo não encontrado: id " + id));

        String normalizedName = request.name().trim();
        if (!material.getName().equalsIgnoreCase(normalizedName)
                && materialRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Já existe um insumo com o nome '" + normalizedName + "'.");
        }

        material.setName(normalizedName);
        material.setUnit(request.unit().trim());
        if (request.currentQuantity() != null) {
            material.setCurrentQuantity(request.currentQuantity());
        }
        if (request.minimumQuantity() != null) {
            material.setMinimumQuantity(request.minimumQuantity());
        }

        return MaterialResponseDTO.from(materialRepository.save(material));
    }
}