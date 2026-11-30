package br.com.littlesummit.backend.controller;

import br.com.littlesummit.backend.dto.MaterialRequestDTO;
import br.com.littlesummit.backend.dto.MaterialResponseDTO;
import br.com.littlesummit.backend.service.MaterialService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping
    public List<MaterialResponseDTO> findAll() {
        return materialService.findAll();
    }

    @GetMapping("/low-stock")
    public List<MaterialResponseDTO> findLowStock() {
        return materialService.findLowStock();
    }

    @PostMapping
    public ResponseEntity<MaterialResponseDTO> create(@Valid @RequestBody MaterialRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materialService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaterialResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody MaterialRequestDTO request) {
        return ResponseEntity.ok(materialService.update(id, request));
    }
}