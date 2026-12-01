package br.com.williammodas.estoque.domain.repository;

import br.com.williammodas.estoque.domain.model.Produto;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository {

    Produto salvar(Produto produto);

    Optional<Produto> buscarPorId(Long id);

    /** Filtros opcionais: passe null para ignorar. */
    List<Produto> listar(Long categoriaId, String nomeContem);

    List<Produto> listarTodos();

    boolean existeComCategoria(Long categoriaId);

    boolean existeComFornecedor(Long fornecedorId);
}
