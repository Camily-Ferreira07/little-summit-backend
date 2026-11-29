package br.com.littlesummit.backend.controller;

import br.com.littlesummit.backend.dto.ProductionOrderResponseDTO;
import br.com.littlesummit.backend.dto.ProductionSimulationRequestDTO;
import br.com.littlesummit.backend.dto.ProductionSimulationResponseDTO;
import br.com.littlesummit.backend.service.ProductionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de simulação, execução e consulta de ordens de produção ({@code /api/production}).
 */
@RestController
@RequestMapping("/api/production")
@RequiredArgsConstructor
public class ProductionController {

    private final ProductionService productionService;

    /**
     * Simula uma produção sem alterar o estoque.
     *
     * @param request produto e quantidade desejada
     * @return viabilidade e necessidade de cada insumo
     */
    @PostMapping("/simulate")
    public ProductionSimulationResponseDTO simular(@Valid @RequestBody ProductionSimulationRequestDTO request) {
        return productionService.simular(request);
    }

    /**
     * Executa uma ordem de produção (HTTP 201 em caso de sucesso, HTTP 400 se faltar insumo).
     *
     * @param request        produto e quantidade a produzir
     * @param authentication usuário autenticado
     * @return ordem de produção criada
     */
    @PostMapping
    public ResponseEntity<ProductionOrderResponseDTO> executar(
            @Valid @RequestBody ProductionSimulationRequestDTO request,
            Authentication authentication) {
        ProductionOrderResponseDTO order = productionService.executar(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    /**
     * Lista as ordens de produção, da mais recente para a mais antiga.
     *
     * @return ordens de produção
     */
    @GetMapping
    public List<ProductionOrderResponseDTO> listar() {
        return productionService.listar();
    }
}
