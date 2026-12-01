package br.com.williammodas.estoque.infrastructure.event;

import br.com.williammodas.estoque.application.port.PublicadorDeEventos;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class SpringPublicadorDeEventos implements PublicadorDeEventos {

    private final ApplicationEventPublisher publisher;

    public SpringPublicadorDeEventos(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publicar(Object evento) {
        publisher.publishEvent(evento);
    }
}
