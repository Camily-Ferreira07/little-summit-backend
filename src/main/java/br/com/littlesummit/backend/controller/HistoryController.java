package br.com.littlesummit.backend.controller;

import br.com.littlesummit.backend.dto.HistoryResponseDTO;
import br.com.littlesummit.backend.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoint de consulta do histórico de auditoria ({@code /api/history}).
 */
@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    /**
     * Lista o histórico completo, do mais recente para o mais antigo.
     *
     * @return registros de auditoria
     */
    @GetMapping
    public List<HistoryResponseDTO> listar() {
        return historyService.listar();
    }
}
