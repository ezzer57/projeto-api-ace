package br.com.williammodas.estoque.domain.exception;

/**
 * Recurso inexistente (ex.: produto com ID informado não existe).
 * A camada web traduz para HTTP 404.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public static RecursoNaoEncontradoException de(String recurso, Object identificador) {
        return new RecursoNaoEncontradoException(recurso + " não encontrado(a): " + identificador);
    }
}
