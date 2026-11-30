
package br.com.littlesummit.backend.controller;

import br.com.littlesummit.backend.dto.ProductResponseDTO;
import br.com.littlesummit.backend.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pela consulta de produtos.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    /**
     * Lista todos os produtos cadastrados.
     */
    @GetMapping
    public List<ProductResponseDTO> findAll() {
        return productRepository.findAllByOrderByNameAsc()
                .stream()
                .map(ProductResponseDTO::from)
                .toList();
    }

    /**
     * Lista somente os produtos ativos.
     */
    @GetMapping("/active")
    public List<ProductResponseDTO> findActive() {
        return productRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(ProductResponseDTO::from)
                .toList();
    }
}
