package br.com.williammodas.estoque.application.consulta;

import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.model.Variacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Resultados de leitura devolvidos pelos casos de uso. */
public final class Consultas {

    private Consultas() {
    }

    public record ProdutoDetalhado(Produto produto, List<Variacao> variacoes) {
        public int totalEmEstoque() {
            return variacoes.stream().mapToInt(Variacao::getQuantidade).sum();
        }
    }

    public record ItemEstoqueBaixo(Long variacaoId, String sku, String produto, String tamanho, String cor,
                                   int quantidade, int estoqueMinimo, int sugestaoReposicao) {
    }

    public record ValorPorCategoria(String categoria, int pecas, BigDecimal valorCusto, BigDecimal valorVenda) {
    }

    public record ValorEmEstoque(int totalPecas, BigDecimal valorCusto, BigDecimal valorVenda,
                                 List<ValorPorCategoria> porCategoria) {
    }

    public record ItemParado(Long variacaoId, String sku, String produto, String tamanho, String cor,
                             int quantidade, BigDecimal valorParadoCusto) {
    }

    public record RelatorioProdutosParados(int dias, LocalDate semVendaDesde, BigDecimal valorTotalParado,
                                           List<ItemParado> itens) {
    }
}
