package br.com.williammodas.estoque.application.port;

/** GoF Observer — lado do "sujeito": o caso de uso publica, os ouvintes reagem. */
public interface PublicadorDeEventos {

    void publicar(Object evento);
}
