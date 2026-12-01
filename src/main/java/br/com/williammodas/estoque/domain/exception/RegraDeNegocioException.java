package br.com.williammodas.estoque.domain.exception;

/**
 * Violação de uma regra de negócio do domínio (ex.: saída maior que o saldo).
 * A camada web traduz para HTTP 422.
 */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
