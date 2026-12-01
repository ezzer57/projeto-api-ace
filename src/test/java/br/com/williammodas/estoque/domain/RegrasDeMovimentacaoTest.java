package br.com.williammodas.estoque.domain;

import br.com.williammodas.estoque.domain.exception.EstoqueInsuficienteException;
import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import br.com.williammodas.estoque.domain.model.Variacao;
import br.com.williammodas.estoque.domain.movimentacao.CatalogoDeRegras;
import br.com.williammodas.estoque.domain.movimentacao.Regras;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegrasDeMovimentacaoTest {

    private final CatalogoDeRegras catalogo = CatalogoDeRegras.padrao();

    private Variacao variacao(int saldo) {
        return new Variacao(1L, 1L, "WM1-P-PRETO", "P", "Preto", saldo, 1);
    }

    @ParameterizedTest
    @EnumSource(TipoMovimentacao.class)
    @DisplayName("Todo tipo de movimentação tem uma estratégia registrada")
    void todoTipoTemEstrategia(TipoMovimentacao tipo) {
        assertThat(catalogo.para(tipo).tipo()).isEqualTo(tipo);
    }

    @Test
    void entradaEDevolucaoSomam() {
        Variacao v = variacao(2);
        catalogo.para(TipoMovimentacao.ENTRADA_COMPRA).aplicar(v, 5, null);
        catalogo.para(TipoMovimentacao.DEVOLUCAO_CLIENTE).aplicar(v, 1, null);
        assertThat(v.getQuantidade()).isEqualTo(8);
    }

    @Test
    void vendaSubtraiERespeitaSaldo() {
        Variacao v = variacao(2);
        catalogo.para(TipoMovimentacao.SAIDA_VENDA).aplicar(v, 2, null);
        assertThat(v.getQuantidade()).isZero();
        assertThatThrownBy(() -> catalogo.para(TipoMovimentacao.SAIDA_VENDA).aplicar(v, 1, null))
                .isInstanceOf(EstoqueInsuficienteException.class);
    }

    @Test
    @DisplayName("RN02 — perda e ajuste exigem motivo")
    void perdaEAjusteExigemMotivo() {
        Variacao v = variacao(5);
        assertThatThrownBy(() -> catalogo.para(TipoMovimentacao.SAIDA_PERDA).aplicar(v, 1, " "))
                .isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> catalogo.para(TipoMovimentacao.AJUSTE_INVENTARIO).aplicar(v, 4, null))
                .isInstanceOf(RegraDeNegocioException.class);
        assertThat(v.getQuantidade()).isEqualTo(5);

        catalogo.para(TipoMovimentacao.AJUSTE_INVENTARIO).aplicar(v, 4, "Contagem mensal");
        assertThat(v.getQuantidade()).isEqualTo(4);
    }

    @Test
    void catalogoRecusaRegraDuplicada() {
        assertThatThrownBy(() -> new CatalogoDeRegras(List.of(new Regras.SaidaPorVenda(), new Regras.SaidaPorVenda())))
                .isInstanceOf(IllegalStateException.class);
    }
}
