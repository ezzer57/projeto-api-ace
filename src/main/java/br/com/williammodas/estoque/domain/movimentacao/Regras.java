package br.com.williammodas.estoque.domain.movimentacao;

import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import br.com.williammodas.estoque.domain.model.Variacao;

/** Implementações concretas das estratégias de movimentação. */
public final class Regras {

    private Regras() {
    }

    private static void exigirMotivo(String motivo, TipoMovimentacao tipo) {
        if (motivo == null || motivo.isBlank()) {
            throw new RegraDeNegocioException("Informe o motivo para movimentações do tipo " + tipo + ".");
        }
    }

    public static final class EntradaPorCompra implements RegraDeMovimentacao {
        @Override
        public TipoMovimentacao tipo() {
            return TipoMovimentacao.ENTRADA_COMPRA;
        }

        @Override
        public void aplicar(Variacao variacao, int quantidade, String motivo) {
            variacao.entrar(quantidade);
        }
    }

    public static final class SaidaPorVenda implements RegraDeMovimentacao {
        @Override
        public TipoMovimentacao tipo() {
            return TipoMovimentacao.SAIDA_VENDA;
        }

        @Override
        public void aplicar(Variacao variacao, int quantidade, String motivo) {
            variacao.retirar(quantidade);
        }
    }

    public static final class DevolucaoDeCliente implements RegraDeMovimentacao {
        @Override
        public TipoMovimentacao tipo() {
            return TipoMovimentacao.DEVOLUCAO_CLIENTE;
        }

        @Override
        public void aplicar(Variacao variacao, int quantidade, String motivo) {
            variacao.entrar(quantidade);
        }
    }

    /** RN02 — perda exige motivo. */
    public static final class SaidaPorPerda implements RegraDeMovimentacao {
        @Override
        public TipoMovimentacao tipo() {
            return TipoMovimentacao.SAIDA_PERDA;
        }

        @Override
        public void aplicar(Variacao variacao, int quantidade, String motivo) {
            exigirMotivo(motivo, tipo());
            variacao.retirar(quantidade);
        }
    }

    /** RN02 + RN03 — a quantidade informada é o saldo contado, e o motivo é obrigatório. */
    public static final class AjusteDeInventario implements RegraDeMovimentacao {
        @Override
        public TipoMovimentacao tipo() {
            return TipoMovimentacao.AJUSTE_INVENTARIO;
        }

        @Override
        public void aplicar(Variacao variacao, int quantidade, String motivo) {
            exigirMotivo(motivo, tipo());
            variacao.ajustarPara(quantidade);
        }
    }
}
