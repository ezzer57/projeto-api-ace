package br.com.williammodas.estoque.infrastructure.event;

import br.com.williammodas.estoque.domain.event.EstoqueBaixoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * GoF Observer — ouvinte do evento de estoque baixo (RF11).
 * No MVP registra o alerta no log; uma evolução natural é enviar mensagem de WhatsApp/e-mail
 * à gerência, criando outro ouvinte sem alterar o caso de uso.
 */
@Component
public class AlertaEstoqueBaixoListener {

    private static final Logger log = LoggerFactory.getLogger(AlertaEstoqueBaixoListener.class);

    @EventListener
    public void aoFicarComEstoqueBaixo(EstoqueBaixoEvent evento) {
        log.warn("ALERTA DE ESTOQUE BAIXO — SKU {}: saldo {} (mínimo {}).",
                evento.sku(), evento.quantidadeAtual(), evento.estoqueMinimo());
    }
}
