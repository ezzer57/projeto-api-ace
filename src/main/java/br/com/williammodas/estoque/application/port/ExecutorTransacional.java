package br.com.williammodas.estoque.application.port;

import java.util.function.Supplier;

/**
 * Porta para executar um bloco de forma atômica (tudo ou nada).
 * Mantém a camada de aplicação livre do Spring (SOLID — DIP); a implementação real
 * usa o TransactionTemplate em infrastructure.config.
 */
public interface ExecutorTransacional {

    <T> T executar(Supplier<T> acao);
}
