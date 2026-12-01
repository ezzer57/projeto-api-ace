package br.com.williammodas.estoque.domain.movimentacao;

import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import br.com.williammodas.estoque.domain.model.Variacao;

/**
 * GoF Strategy: cada tipo de movimentação tem sua própria regra de como alterar o saldo.
 * Para criar um tipo novo basta uma nova implementação, sem mexer no caso de uso (SOLID — OCP).
 */
public interface RegraDeMovimentacao {

    TipoMovimentacao tipo();

    void aplicar(Variacao variacao, int quantidade, String motivo);
}
