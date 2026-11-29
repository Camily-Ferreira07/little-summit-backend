package br.com.littlesummit.backend.service;

import br.com.littlesummit.backend.dto.HistoryResponseDTO;
import br.com.littlesummit.backend.model.History;
import br.com.littlesummit.backend.model.User;
import br.com.littlesummit.backend.repository.HistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço de auditoria: grava e consulta o histórico das operações realizadas pelos usuários.
 */
@Service
@RequiredArgsConstructor
public class HistoryService {

    private static final int MAX_DESCRIPTION = 255;

    private final HistoryRepository historyRepository;

    /**
     * Registra uma operação no histórico de auditoria.
     *
     * <p>Participa da transação de quem o chama: se a operação principal falhar e sofrer rollback,
     * o registro de auditoria também é desfeito.</p>
     *
     * @param user        usuário que realizou a operação
     * @param action      ação executada (ex.: CREATE, UPDATE, PRODUCTION)
     * @param entity      entidade afetada (ex.: MATERIAL, PRODUCT, ORDER, USER)
     * @param entityId    identificador da entidade afetada
     * @param description descrição legível da operação (truncada em 255 caracteres)
     */
    @Transactional
    public void registrar(User user, String action, String entity, Long entityId, String description) {
        String texto = description == null ? "" : description;
        if (texto.length() > MAX_DESCRIPTION) {
            texto = texto.substring(0, MAX_DESCRIPTION);
        }

        History history = History.builder()
                .user(user)
                .action(action)
                .entity(entity)
                .entityId(entityId)
                .description(texto)
                .build();
        historyRepository.save(history);
    }

    /**
     * Lista todo o histórico, do registro mais recente para o mais antigo.
     *
     * @return registros de auditoria em ordem decrescente de data
     */
    @Transactional(readOnly = true)
    public List<HistoryResponseDTO> listar() {
        return historyRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(HistoryResponseDTO::from)
                .toList();
    }
}
