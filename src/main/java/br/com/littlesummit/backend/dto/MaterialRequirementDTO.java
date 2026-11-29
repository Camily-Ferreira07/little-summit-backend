package br.com.littlesummit.backend.dto;

import java.math.BigDecimal;

/**
 * Necessidade de um insumo para uma produção, comparada ao saldo atual em estoque.
 *
 * @param materialId   identificador do insumo
 * @param materialName nome do insumo
 * @param unit         unidade de medida do insumo
 * @param required     quantidade necessária (quantidade por unidade x unidades a produzir)
 * @param available    saldo atual em estoque
 * @param missing      quantidade que falta (zero quando há saldo suficiente)
 * @param sufficient   {@code true} quando o saldo cobre a necessidade
 */
public record MaterialRequirementDTO(
        Long materialId,
        String materialName,
        String unit,
        BigDecimal required,
        BigDecimal available,
        BigDecimal missing,
        boolean sufficient
) {
}
