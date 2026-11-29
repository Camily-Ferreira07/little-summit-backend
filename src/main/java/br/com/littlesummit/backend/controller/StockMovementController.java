package br.com.littlesummit.backend.controller;

import br.com.littlesummit.backend.dto.StockMovementRequestDTO;
import br.com.littlesummit.backend.dto.StockMovementResponseDTO;
import br.com.littlesummit.backend.service.StockMovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de consulta e registro de movimentações de estoque ({@code /api/stock-movements}).
 */
@RestController
@RequestMapping("/api/stock-movements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    /**
     * Lista todas as movimentações, da mais recente para a mais antiga.
     *
     * @return movimentações de estoque
     */
    @GetMapping
    public List<StockMovementResponseDTO> listar() {
        return stockMovementService.listar();
    }

    /**
     * Lista as movimentações de um insumo.
     *
     * @param id identificador do insumo
     * @return movimentações do insumo
     */
    @GetMapping("/material/{id}")
    public List<StockMovementResponseDTO> listarPorInsumo(@PathVariable Long id) {
        return stockMovementService.listarPorInsumo(id);
    }

    /**
     * Registra uma entrada (IN) ou um ajuste (ADJUSTMENT) manual de estoque.
     *
     * @param request        dados da movimentação
     * @param authentication usuário autenticado
     * @return movimentação registrada (HTTP 201)
     */
    @PostMapping
    public ResponseEntity<StockMovementResponseDTO> registrar(
            @Valid @RequestBody StockMovementRequestDTO request,
            Authentication authentication) {
        StockMovementResponseDTO movement = stockMovementService.registrar(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(movement);
    }
}
