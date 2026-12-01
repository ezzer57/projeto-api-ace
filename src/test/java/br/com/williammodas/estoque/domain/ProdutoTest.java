package br.com.williammodas.estoque.domain;

import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.model.Variacao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProdutoTest {

    private Produto produtoSalvo() {
        return new Produto(12L, "Camisa Polo", null, 1L, null,
                new BigDecimal("40.00"), new BigDecimal("100.00"), true);
    }

    @Test
    @DisplayName("Information Expert — produto calcula a própria margem")
    void calculaMargem() {
        assertThat(produtoSalvo().margemPercentual()).isEqualByComparingTo("60.00");
    }

    @Test
    @DisplayName("RN07 — preço de venda zero e custo negativo são recusados")
    void validaPrecos() {
        assertThatThrownBy(() -> Produto.novo("Calça", null, 1L, null, BigDecimal.TEN, BigDecimal.ZERO))
                .isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> Produto.novo("Calça", null, 1L, null, new BigDecimal("-1"), BigDecimal.TEN))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("Nome e categoria são obrigatórios")
    void camposObrigatorios() {
        assertThatThrownBy(() -> Produto.novo(" ", null, 1L, null, BigDecimal.ONE, BigDecimal.TEN))
                .isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> Produto.novo("Calça", null, null, null, BigDecimal.ONE, BigDecimal.TEN))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("Creator — produto cria a variação com saldo zero e SKU padronizado")
    void criaVariacaoComSku() {
        Variacao v = produtoSalvo().criarVariacao("m", "Azul Marinho", 3);
        assertThat(v.getSku()).isEqualTo("WM12-M-AZULMARINHO");
        assertThat(v.getTamanho()).isEqualTo("M");
        assertThat(v.getQuantidade()).isZero();
        assertThat(v.getEstoqueMinimo()).isEqualTo(3);
    }

    @Test
    @DisplayName("SKU remove acentos e espaços da cor")
    void skuSemAcento() {
        assertThat(produtoSalvo().criarVariacao("GG", "Pêssego Claro", 1).getSku()).isEqualTo("WM12-GG-PESSEGOCLARO");
    }

    @Test
    @DisplayName("RN08 — produto desativado não recebe variação")
    void desativadoNaoRecebeVariacao() {
        Produto p = produtoSalvo();
        p.desativar();
        assertThatThrownBy(() -> p.criarVariacao("P", "Preto", 1)).isInstanceOf(RegraDeNegocioException.class);
    }
}
