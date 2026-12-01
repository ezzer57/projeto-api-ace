package br.com.williammodas.estoque.application;

import br.com.williammodas.estoque.application.port.ExecutorTransacional;

import java.util.function.Supplier;

/** Dublê de teste: executa o bloco diretamente, sem banco. */
public class SemTransacao implements ExecutorTransacional {

    @Override
    public <T> T executar(Supplier<T> acao) {
        return acao.get();
    }
}
