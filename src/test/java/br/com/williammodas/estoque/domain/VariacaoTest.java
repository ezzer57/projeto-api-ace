package br.com.williammodas.estoque.domain;

import br.com.williammodas.estoque.domain.exception.EstoqueInsuficienteException;
import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.Variacao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VariacaoTest {

    private Variacao variacaoComSaldo(int saldo, int minimo) {
        return new Variacao(1L, 10L, "WM10-M-AZUL", "M", "Azul", saldo, minimo);
    }

    @Test
    @DisplayName("Entrada soma ao saldo")
    void entradaSomaAoSaldo() {
        Variacao v = variacaoComSaldo(5, 2);
        v.entrar(3);
        assertThat(v.getQuantidade()).isEqualTo(8);
    }

    @Test
    @DisplayName("RN01 — saída maior que o saldo é recusada e o saldo não muda")
    void saidaMaiorQueSaldoERecusada() {
        Variacao v = variacaoComSaldo(2, 1);
        assertThatThrownBy(() -> v.retirar(3))
                .isInstanceOf(EstoqueInsuficienteException.class)
                .hasMessageContaining("WM10-M-AZUL");
        assertThat(v.getQuantidade()).isEqualTo(2);
    }

    @Test
    @DisplayName("Quantidade zero ou negativa é recusada em entrada e saída")
    void quantidadeInvalidaERecusada() {
        Variacao v = variacaoComSaldo(5, 2);
        assertThatThrownBy(() -> v.entrar(0)).isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> v.retirar(-1)).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("RN03 — ajuste de inventário define o saldo contado, inclusive zero")
    void ajusteDefineSaldo() {
        Variacao v = variacaoComSaldo(7, 2);
        v.ajustarPara(0);
        assertThat(v.getQuantidade()).isZero();
    }

    @Test
    @DisplayName("RN06 — estoque baixo quando saldo ≤ mínimo, com sugestão até 2× o mínimo")
    void estoqueBaixoESugestao() {
        assertThat(variacaoComSaldo(3, 3).isEstoqueBaixo()).isTrue();
        assertThat(variacaoComSaldo(3, 3).sugestaoDeReposicao()).isEqualTo(3);
        assertThat(variacaoComSaldo(0, 0).sugestaoDeReposicao()).isEqualTo(1);
        assertThat(variacaoComSaldo(4, 3).isEstoqueBaixo()).isFalse();
        assertThat(variacaoComSaldo(4, 3).sugestaoDeReposicao()).isZero();
    }

    @Test
    @DisplayName("Mesma grade ignora maiúsculas e espaços")
    void mesmaGrade() {
        assertThat(variacaoComSaldo(1, 1).mesmaGrade(" m ", "AZUL")).isTrue();
        assertThat(variacaoComSaldo(1, 1).mesmaGrade("G", "Azul")).isFalse();
    }
}
