package br.com.williammodas.estoque.application;

import br.com.williammodas.estoque.application.comando.Comandos.DadosVariacao;
import br.com.williammodas.estoque.application.service.VariacaoService;
import br.com.williammodas.estoque.domain.exception.RecursoNaoEncontradoException;
import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.model.Variacao;
import br.com.williammodas.estoque.domain.repository.ProdutoRepository;
import br.com.williammodas.estoque.domain.repository.VariacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VariacaoServiceTest {

    @Mock
    VariacaoRepository variacoes;
    @Mock
    ProdutoRepository produtos;

    VariacaoService service;

    @BeforeEach
    void setUp() {
        service = new VariacaoService(variacoes, produtos, new SemTransacao());
    }

    private Produto produto() {
        return new Produto(5L, "Bermuda Sarja", null, 4L, null, new BigDecimal("40"), new BigDecimal("79.90"), true);
    }

    @Test
    @DisplayName("Adiciona variação nova com SKU gerado")
    void adicionaVariacao() {
        when(produtos.buscarPorId(5L)).thenReturn(Optional.of(produto()));
        when(variacoes.listarPorProduto(5L)).thenReturn(List.of());
        when(variacoes.buscarPorSku("WM5-40-BEGE")).thenReturn(Optional.empty());
        when(variacoes.salvar(any())).thenAnswer(inv -> inv.getArgument(0));

        Variacao criada = service.adicionar(5L, new DadosVariacao("40", "Bege", 2));

        assertThat(criada.getSku()).isEqualTo("WM5-40-BEGE");
        assertThat(criada.getQuantidade()).isZero();
    }

    @Test
    @DisplayName("RN05 — recusa tamanho + cor repetidos no mesmo produto")
    void recusaGradeRepetida() {
        when(produtos.buscarPorId(5L)).thenReturn(Optional.of(produto()));
        when(variacoes.listarPorProduto(5L))
                .thenReturn(List.of(new Variacao(1L, 5L, "WM5-40-BEGE", "40", "Bege", 3, 2)));

        assertThatThrownBy(() -> service.adicionar(5L, new DadosVariacao("40", "bege", 2)))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(variacoes, never()).salvar(any());
    }

    @Test
    void produtoInexistente() {
        when(produtos.buscarPorId(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.adicionar(9L, new DadosVariacao("P", "Preto", 1)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
