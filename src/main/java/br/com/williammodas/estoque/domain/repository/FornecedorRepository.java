package br.com.williammodas.estoque.domain.repository;

import br.com.williammodas.estoque.domain.model.Fornecedor;

import java.util.List;
import java.util.Optional;

public interface FornecedorRepository {

    Fornecedor salvar(Fornecedor fornecedor);

    Optional<Fornecedor> buscarPorId(Long id);

    List<Fornecedor> listarTodos();

    void excluir(Long id);
}
