package br.com.williammodas.estoque.domain.model;

/** Tipos de movimentação de estoque. Cada um tem uma estratégia em domain.movimentacao. */
public enum TipoMovimentacao {

    ENTRADA_COMPRA("Entrada por compra de fornecedor"),
    SAIDA_VENDA("Saída por venda"),
    DEVOLUCAO_CLIENTE("Devolução de cliente"),
    SAIDA_PERDA("Saída por perda (defeito, avaria, extravio)"),
    AJUSTE_INVENTARIO("Ajuste de inventário (contagem física)");

    private final String descricao;

    TipoMovimentacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
