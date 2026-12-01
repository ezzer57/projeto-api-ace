package br.com.williammodas.estoque.domain.exception;

/** RN01 — saída maior que o saldo disponível. */
public class EstoqueInsuficienteException extends RegraDeNegocioException {

    public EstoqueInsuficienteException(String sku, int saldo, int solicitado) {
        super("Estoque insuficiente para o SKU " + sku + ": saldo " + saldo + ", solicitado " + solicitado + ".");
    }
}
