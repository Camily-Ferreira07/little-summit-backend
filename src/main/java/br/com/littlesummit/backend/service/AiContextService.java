
package br.com.littlesummit.backend.service;

import br.com.littlesummit.backend.model.Material;
import br.com.littlesummit.backend.model.Product;
import br.com.littlesummit.backend.model.ProductMaterial;
import br.com.littlesummit.backend.repository.MaterialRepository;
import br.com.littlesummit.backend.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AiContextService {

    private final MaterialRepository materialRepository;
    private final ProductRepository productRepository;

    private static final BigDecimal MARGEM_ALERTA =
            new BigDecimal("1.30");

    @Transactional(readOnly = true)
    public String gerarContexto() {

        List<Material> materiais =
                materialRepository.findAllByOrderByNameAsc();

        List<Product> produtos =
                productRepository.findByActiveTrueOrderByNameAsc();

        StringBuilder contexto = new StringBuilder();

        contexto.append("DADOS DA LITTLE SUMMIT STUDIO\n");

        contexto.append("Consulta realizada em: ")
                .append(LocalDateTime.now())
                .append("\n\n");

        contexto.append("=== RESUMO GERAL ===\n");

        contexto.append("Total de materiais: ")
                .append(materiais.size())
                .append("\n");

        contexto.append("Produtos ativos: ")
                .append(produtos.size())
                .append("\n");

        long criticos = materiais.stream()
                .filter(m -> classificarEstoque(m)
                        .equals("CRITICO"))
                .count();

        long baixos = materiais.stream()
                .filter(m -> classificarEstoque(m)
                        .equals("BAIXO"))
                .count();

        long esgotados = materiais.stream()
                .filter(m -> classificarEstoque(m)
                        .equals("ESGOTADO"))
                .count();

        contexto.append("Materiais críticos: ")
                .append(criticos)
                .append("\n");

        contexto.append("Materiais com estoque baixo: ")
                .append(baixos)
                .append("\n");

        contexto.append("Materiais esgotados: ")
                .append(esgotados)
                .append("\n\n");

        contexto.append("=== ESTOQUE DE MATERIAIS ===\n");

        for (Material material : materiais) {

            contexto.append("Material: ")
                    .append(material.getName())
                    .append("\n");

            contexto.append("Quantidade atual: ")
                    .append(formatar(material.getCurrentQuantity()))
                    .append(" ")
                    .append(material.getUnit())
                    .append("\n");

            contexto.append("Quantidade mínima: ")
                    .append(formatar(material.getMinimumQuantity()))
                    .append(" ")
                    .append(material.getUnit())
                    .append("\n");

            contexto.append("Situação: ")
                    .append(classificarEstoque(material))
                    .append("\n\n");
        }

        contexto.append("=== PRODUTOS E CAPACIDADE PRODUTIVA ===\n");

        for (Product produto : produtos) {

            contexto.append("Produto: ")
                    .append(produto.getName())
                    .append("\n");

            contexto.append("ID: ")
                    .append(produto.getId())
                    .append("\n");

            contexto.append("Descrição: ")
                    .append(produto.getDescription())
                    .append("\n");

            contexto.append("Composição por unidade:\n");

            for (ProductMaterial composicao :
                    produto.getMaterials()) {

                contexto.append("- ")
                        .append(composicao.getMaterial().getName())
                        .append(": ")
                        .append(formatar(composicao.getQuantityPerUnit()))
                        .append(" ")
                        .append(composicao.getMaterial().getUnit())
                        .append("\n");
            }

            BigDecimal capacidade =
                    calcularCapacidade(produto);

            contexto.append("Capacidade máxima individual: ")
                    .append(capacidade == null
                            ? "Não calculável"
                            : formatar(capacidade) + " unidades")
                    .append("\n\n");
        }

        contexto.append("""
                OBSERVAÇÕES:
                - As capacidades são calculadas individualmente.
                - Produtos podem compartilhar os mesmos materiais.
                - Não some as capacidades como se fossem simultâneas.
                - Os dados representam o momento da consulta.
                - Não há previsão de demanda ou prazo de fornecedores.
                - O contexto contém apenas informações de consulta.
                """);

        return contexto.toString();
    }

    private String classificarEstoque(Material material) {

        BigDecimal atual = material.getCurrentQuantity();
        BigDecimal minimo = material.getMinimumQuantity();

        if (atual.signum() <= 0) {
            return "ESGOTADO";
        }

        if (atual.compareTo(minimo) <= 0) {
            return "CRITICO";
        }

        BigDecimal limiteAlerta =
                minimo.multiply(MARGEM_ALERTA);

        if (atual.compareTo(limiteAlerta) <= 0) {
            return "BAIXO";
        }

        return "SAUDAVEL";
    }

    private BigDecimal calcularCapacidade(Product produto) {

        if (produto.getMaterials() == null ||
                produto.getMaterials().isEmpty()) {

            return null;
        }

        BigDecimal capacidade = null;

        for (ProductMaterial composicao :
                produto.getMaterials()) {

            BigDecimal disponivel =
                    composicao.getMaterial().getCurrentQuantity();

            BigDecimal necessario =
                    composicao.getQuantityPerUnit();

            if (necessario == null ||
                    necessario.signum() <= 0) {

                return null;
            }

            BigDecimal quantidadePossivel =
                    disponivel.max(BigDecimal.ZERO)
                            .divide(
                                    necessario,
                                    0,
                                    RoundingMode.DOWN
                            );

            if (capacidade == null ||
                    quantidadePossivel.compareTo(capacidade) < 0) {

                capacidade = quantidadePossivel;
            }
        }

        return capacidade;
    }

    private String formatar(BigDecimal valor) {

        return valor.stripTrailingZeros()
                .toPlainString();
    }
}
