package br.com.williammodas.estoque.application.comando;

import br.com.williammodas.estoque.domain.model.TipoMovimentacao;

import java.math.BigDecimal;

/** Dados de entrada dos casos de uso (independentes do formato HTTP). */
public final class Comandos {

    private Comandos() {
    }

    public record DadosFornecedor(String nome, String cnpj, String telefone, String email) {
    }

    public record DadosProduto(String nome, String descricao, Long categoriaId, Long fornecedorId,
                               BigDecimal precoCusto, BigDecimal precoVenda) {
    }

    public record DadosVariacao(String tamanho, String cor, int estoqueMinimo) {
    }

    public record RegistrarMovimentacao(Long variacaoId, TipoMovimentacao tipo, int quantidade,
                                        String motivo, String responsavel) {
    }
}
