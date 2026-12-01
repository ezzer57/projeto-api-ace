package br.com.williammodas.estoque.application;

import br.com.williammodas.estoque.application.consulta.Consultas.ItemEstoqueBaixo;
import br.com.williammodas.estoque.application.consulta.Consultas.RelatorioProdutosParados;
import br.com.williammodas.estoque.application.consulta.Consultas.ValorEmEstoque;
import br.com.williammodas.estoque.application.service.RelatorioService;
import br.com.williammodas.estoque.domain.model.Categoria;
import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.model.Variacao;
import br.com.williammodas.estoque.domain.repository.CategoriaRepository;
import br.com.williammodas.estoque.domain.repository.MovimentacaoRepository;
import br.com.williammodas.estoque.domain.repository.ProdutoRepository;
import br.com.williammodas.estoque.domain.repository.VariacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RelatorioServiceTest {

    @Mock
    VariacaoRepository variacoes;
    @Mock
    ProdutoRepository produtos;
    @Mock
    CategoriaRepository categorias;
    @Mock
    MovimentacaoRepository movimentacoes;

    RelatorioService service;

    private final Produto camisa = new Produto(1L, "Camisa", null, 1L, null,
            new BigDecimal("40.00"), new BigDecimal("100.00"), true);
    private final Produto calcaInativa = new Produto(2L, "Calça", null, 2L, null,
            new BigDecimal("50.00"), new BigDecimal("120.00"), false);

    @BeforeEach
    void setUp() {
        Clock relogio = Clock.fixed(Instant.parse("2026-11-25T12:00:00Z"), ZoneId.of("America/Fortaleza"));
        service = new RelatorioService(variacoes, produtos, categorias, movimentacoes, relogio);
        when(produtos.listarTodos()).thenReturn(List.of(camisa, calcaInativa));
    }

    @Test
    void estoqueBaixoIgnoraProdutoInativoEOrdenaPeloMaisCritico() {
        when(variacoes.listarComEstoqueBaixo()).thenReturn(List.of(
                new Variacao(1L, 1L, "WM1-M-AZUL", "M", "Azul", 2, 3),
                new Variacao(2L, 1L, "WM1-G-AZUL", "G", "Azul", 0, 3),
                new Variacao(3L, 2L, "WM2-40-AZUL", "40", "Azul", 0, 2)));

        List<ItemEstoqueBaixo> itens = service.estoqueBaixo();

        assertThat(itens).extracting(ItemEstoqueBaixo::sku).containsExactly("WM1-G-AZUL", "WM1-M-AZUL");
        assertThat(itens.get(0).sugestaoReposicao()).isEqualTo(6);
    }

    @Test
    void valorEmEstoqueSomaCustoEVendaPorCategoria() {
        when(categorias.listarTodas()).thenReturn(List.of(new Categoria(1L, "Camisas"), new Categoria(2L, "Calças")));
        when(variacoes.listarComSaldo()).thenReturn(List.of(
                new Variacao(1L, 1L, "WM1-M-AZUL", "M", "Azul", 3, 1),
                new Variacao(3L, 2L, "WM2-40-AZUL", "40", "Azul", 2, 1)));

        ValorEmEstoque valor = service.valorEmEstoque();

        assertThat(valor.totalPecas()).isEqualTo(5);
        assertThat(valor.valorCusto()).isEqualByComparingTo("220.00");
        assertThat(valor.valorVenda()).isEqualByComparingTo("540.00");
        assertThat(valor.porCategoria()).hasSize(2);
    }

    @Test
    void produtosParadosSaoOsQueTemSaldoESemVendaNoPeriodo() {
        when(variacoes.listarComSaldo()).thenReturn(List.of(
                new Variacao(1L, 1L, "WM1-M-AZUL", "M", "Azul", 3, 1),
                new Variacao(4L, 1L, "WM1-P-AZUL", "P", "Azul", 5, 1)));
        when(movimentacoes.variacoesVendidasDesde(any())).thenReturn(Set.of(1L));

        RelatorioProdutosParados relatorio = service.produtosParados(30);

        assertThat(relatorio.itens()).extracting(i -> i.sku()).containsExactly("WM1-P-AZUL");
        assertThat(relatorio.valorTotalParado()).isEqualByComparingTo("200.00");
        assertThat(relatorio.semVendaDesde()).hasToString("2026-10-26");
    }
}
