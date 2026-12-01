package br.com.williammodas.estoque.web.dto;

import br.com.williammodas.estoque.application.comando.Comandos;
import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Corpos de requisição HTTP, validados com Bean Validation antes de chegar ao caso de uso. */
public final class Requisicoes {

    private Requisicoes() {
    }

    public record CategoriaRequest(
            @Schema(example = "Camisas") @NotBlank @Size(max = 60) String nome) {
    }

    public record FornecedorRequest(
            @Schema(example = "Confecções Exemplo Ltda") @NotBlank @Size(max = 120) String nome,
            @Schema(example = "11.222.333/0001-81") @Size(max = 18) String cnpj,
            @Schema(example = "(88) 99999-0001") @Size(max = 20) String telefone,
            @Schema(example = "vendas@exemplo.com.br") @Email @Size(max = 120) String email) {

        public Comandos.DadosFornecedor paraComando() {
            return new Comandos.DadosFornecedor(nome, cnpj, telefone, email);
        }
    }

    public record ProdutoRequest(
            @Schema(example = "Camisa Polo Piquet") @NotBlank @Size(max = 120) String nome,
            @Schema(example = "Polo masculina 100% algodão") @Size(max = 500) String descricao,
            @Schema(example = "1") @NotNull Long categoriaId,
            @Schema(example = "1") Long fornecedorId,
            @Schema(example = "45.00") @NotNull @PositiveOrZero BigDecimal precoCusto,
            @Schema(example = "89.90") @NotNull @Positive BigDecimal precoVenda) {

        public Comandos.DadosProduto paraComando() {
            return new Comandos.DadosProduto(nome, descricao, categoriaId, fornecedorId, precoCusto, precoVenda);
        }
    }

    public record VariacaoRequest(
            @Schema(example = "M") @NotBlank @Size(max = 10) String tamanho,
            @Schema(example = "Azul Marinho") @NotBlank @Size(max = 30) String cor,
            @Schema(example = "3") @NotNull @PositiveOrZero Integer estoqueMinimo) {

        public Comandos.DadosVariacao paraComando() {
            return new Comandos.DadosVariacao(tamanho, cor, estoqueMinimo);
        }
    }

    public record EstoqueMinimoRequest(
            @Schema(example = "5") @NotNull @PositiveOrZero Integer estoqueMinimo) {
    }

    public record MovimentacaoRequest(
            @Schema(example = "1") @NotNull Long variacaoId,
            @Schema(example = "SAIDA_VENDA") @NotNull TipoMovimentacao tipo,
            @Schema(example = "2", description = "Para AJUSTE_INVENTARIO, informe o saldo contado na prateleira.")
            @NotNull @PositiveOrZero Integer quantidade,
            @Schema(example = "Venda balcão") @Size(max = 255) String motivo,
            @Schema(example = "Maria") @Size(max = 80) String responsavel) {

        public Comandos.RegistrarMovimentacao paraComando() {
            return new Comandos.RegistrarMovimentacao(variacaoId, tipo, quantidade, motivo, responsavel);
        }
    }
}
