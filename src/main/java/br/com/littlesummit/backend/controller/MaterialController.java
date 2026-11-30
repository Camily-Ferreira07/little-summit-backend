
package br.com.littlesummit.backend.controller;

import br.com.littlesummit.backend.dto.MaterialResponseDTO;
import br.com.littlesummit.backend.repository.MaterialRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pela consulta de materiais
 * e pela identificação de estoque crítico.
 */
@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialRepository materialRepository;

    /**
     * Lista todos os materiais cadastrados.
     */
    @GetMapping
    public List<MaterialResponseDTO> findAll() {
        return materialRepository.findAllByOrderByNameAsc()
                .stream()
                .map(MaterialResponseDTO::from)
                .toList();
    }

    /**
     * Lista os materiais em situação de estoque crítico.
     */
    @GetMapping("/low-stock")
    public List<MaterialResponseDTO> findLowStock() {
        return materialRepository.findLowStockMaterials()
                .stream()
                .map(MaterialResponseDTO::from)
                .toList();
    }
}
