package br.com.littlesummit.backend.dto;

import br.com.littlesummit.backend.model.History;

import java.time.LocalDateTime;

/**
 * Dados de um registro de auditoria devolvidos pela API.
 *
 * @param id          identificador do registro
 * @param userId      identificador do usuário que realizou a ação
 * @param userName    nome do usuário que realizou a ação
 * @param username    login do usuário que realizou a ação
 * @param action      ação executada (ex.: PRODUCTION, STOCK_IN)
 * @param entity      entidade afetada (ex.: ORDER, MATERIAL)
 * @param entityId    identificador da entidade afetada
 * @param description descrição legível da operação
 * @param createdAt   data e hora do registro
 */
public record HistoryResponseDTO(
        Long id,
        Long userId,
        String userName,
        String username,
        String action,
        String entity,
        Long entityId,
        String description,
        LocalDateTime createdAt
) {

    /**
     * Converte a entidade de auditoria no DTO de resposta.
     *
     * @param history registro de auditoria
     * @return DTO correspondente
     */
    public static HistoryResponseDTO from(History history) {
        return new HistoryResponseDTO(
                history.getId(),
                history.getUser().getId(),
                history.getUser().getName(),
                history.getUser().getUsername(),
                history.getAction(),
                history.getEntity(),
                history.getEntityId(),
                history.getDescription(),
                history.getCreatedAt()
        );
    }
}
