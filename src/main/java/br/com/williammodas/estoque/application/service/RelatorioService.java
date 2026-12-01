package br.com.williammodas.estoque.application.service;

import br.com.williammodas.estoque.application.consulta.Consultas.ItemEstoqueBaixo;
import br.com.williammodas.estoque.application.consulta.Consultas.ItemParado;
import br.com.williammodas.estoque.application.consulta.Consultas.RelatorioProdutosParados;
import br.com.williammodas.estoque.application.consulta.Consultas.ValorEmEstoque;
import br.com.williammodas.estoque.application.consulta.Consultas.ValorPorCategoria;
import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.Categoria;
import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.model.Variacao;
import br.com.williammodas.estoque.domain.repository.CategoriaRepository;
import br.com.williammodas.estoque.domain.repository.MovimentacaoRepository;
import br.com.williammodas.estoque.domain.repository.ProdutoRepository;
import br.com.williammodas.estoque.domain.repository.VariacaoRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Relatórios de apoio à decisão (RF08, RF09, RF10). */
public class RelatorioService {

    private final VariacaoRepository variacoes;
    private final ProdutoRepository produtos;
    private final CategoriaRepository categorias;
    private final MovimentacaoRepository movimentacoes;
    private final Clock relogio;

    public RelatorioService(VariacaoRepository variacoes, ProdutoRepository produtos,
                            CategoriaRepository categorias, MovimentacaoRepository movimentacoes, Clock relogio) {
        this.variacoes = variacoes;
        this.produtos = produtos;
        this.categorias = categorias;
        this.movimentacoes = movimentacoes;
        this.relogio = relogio;
    }

    /** RF08 — o que precisa ser reposto, do mais crítico para o menos crítico. */
    public List<ItemEstoqueBaixo> estoqueBaixo() {
        Map<Long, Produto> produtosPorId = produtosPorId();
        return variacoes.listarComEstoqueBaixo().stream()
                .filter(v -> produtoAtivo(produtosPorId, v))
                .map(v -> new ItemEstoqueBaixo(v.getId(), v.getSku(), nomeDoProduto(produtosPorId, v),
                        v.getTamanho(), v.getCor(), v.getQuantidade(), v.getEstoqueMinimo(),
                        v.sugestaoDeReposicao()))
                .sorted(Comparator.comparingInt(ItemEstoqueBaixo::quantidade)
                        .thenComparing(ItemEstoqueBaixo::produto))
                .toList();
    }

    /** RF09 — quanto dinheiro está na prateleira, a custo e a preço de venda. */
    public ValorEmEstoque valorEmEstoque() {
        Map<Long, Produto> produtosPorId = produtosPorId();
        Map<Long, String> nomesCategorias = categorias.listarTodas().stream()
                .collect(Collectors.toMap(Categoria::getId, Categoria::getNome));

        Map<String, Acumulador> porCategoria = new TreeMap<>();
        Acumulador total = new Acumulador();
        for (Variacao v : variacoes.listarComSaldo()) {
            Produto p = produtosPorId.get(v.getProdutoId());
            if (p == null) {
                continue;
            }
            String categoria = nomesCategorias.getOrDefault(p.getCategoriaId(), "Sem categoria");
            porCategoria.computeIfAbsent(categoria, c -> new Acumulador()).somar(v, p);
            total.somar(v, p);
        }

        List<ValorPorCategoria> linhas = porCategoria.entrySet().stream()
                .map(e -> new ValorPorCategoria(e.getKey(), e.getValue().pecas, e.getValue().custo, e.getValue().venda))
                .toList();
        return new ValorEmEstoque(total.pecas, total.custo, total.venda, linhas);
    }

    /** RF10 — variações com saldo e nenhuma venda nos últimos N dias (dinheiro parado). */
    public RelatorioProdutosParados produtosParados(int dias) {
        if (dias < 1) {
            throw new RegraDeNegocioException("O parâmetro 'dias' deve ser pelo menos 1.");
        }
        LocalDateTime desde = LocalDateTime.now(relogio).minusDays(dias);
        Set<Long> vendidas = movimentacoes.variacoesVendidasDesde(desde);
        Map<Long, Produto> produtosPorId = produtosPorId();

        List<ItemParado> itens = variacoes.listarComSaldo().stream()
                .filter(v -> !vendidas.contains(v.getId()))
                .filter(v -> produtosPorId.containsKey(v.getProdutoId()))
                .map(v -> {
                    Produto p = produtosPorId.get(v.getProdutoId());
                    BigDecimal valor = p.getPrecoCusto().multiply(BigDecimal.valueOf(v.getQuantidade()));
                    return new ItemParado(v.getId(), v.getSku(), p.getNome(), v.getTamanho(), v.getCor(),
                            v.getQuantidade(), valor);
                })
                .sorted(Comparator.comparing(ItemParado::valorParadoCusto).reversed())
                .toList();

        BigDecimal total = itens.stream().map(ItemParado::valorParadoCusto).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new RelatorioProdutosParados(dias, desde.toLocalDate(), total, itens);
    }

    private Map<Long, Produto> produtosPorId() {
        return produtos.listarTodos().stream().collect(Collectors.toMap(Produto::getId, Function.identity()));
    }

    private static boolean produtoAtivo(Map<Long, Produto> produtos, Variacao v) {
        Produto p = produtos.get(v.getProdutoId());
        return p != null && p.isAtivo();
    }

    private static String nomeDoProduto(Map<Long, Produto> produtos, Variacao v) {
        return produtos.get(v.getProdutoId()).getNome();
    }

    private static final class Acumulador {
        private int pecas;
        private BigDecimal custo = BigDecimal.ZERO.setScale(2);
        private BigDecimal venda = BigDecimal.ZERO.setScale(2);

        void somar(Variacao v, Produto p) {
            BigDecimal qtd = BigDecimal.valueOf(v.getQuantidade());
            pecas += v.getQuantidade();
            custo = custo.add(p.getPrecoCusto().multiply(qtd));
            venda = venda.add(p.getPrecoVenda().multiply(qtd));
        }
    }
}
