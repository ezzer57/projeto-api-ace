package br.com.williammodas.estoque.infrastructure.config;

import br.com.williammodas.estoque.application.port.ExecutorTransacional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/** Implementa a porta de transação com o Spring. Qualquer RuntimeException desfaz tudo (rollback). */
@Component
public class TransacaoSpringAdapter implements ExecutorTransacional {

    private final TransactionTemplate template;

    public TransacaoSpringAdapter(PlatformTransactionManager transactionManager) {
        this.template = new TransactionTemplate(transactionManager);
    }

    @Override
    public <T> T executar(Supplier<T> acao) {
        return template.execute(status -> acao.get());
    }
}
