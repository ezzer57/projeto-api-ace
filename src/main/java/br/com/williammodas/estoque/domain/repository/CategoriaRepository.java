package br.com.williammodas.estoque.domain.repository;

import br.com.williammodas.estoque.domain.model.Categoria;

import java.util.List;
import java.util.Optional;

/** Porta de saída (DDD Repository). A implementação fica em infrastructure.persistence. */
public interface CategoriaRepository {

    Categoria salvar(Categoria categoria);

    Optional<Categoria> buscarPorId(Long id);

    List<Categoria> listarTodas();

    boolean existePorNome(String nome);

    void excluir(Long id);
}
