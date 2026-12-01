package br.com.williammodas.estoque.infrastructure.persistence.fornecedor;

import br.com.williammodas.estoque.domain.model.Fornecedor;
import br.com.williammodas.estoque.domain.repository.FornecedorRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class FornecedorRepositoryAdapter implements FornecedorRepository {

    private final FornecedorJpaRepository jpa;

    public FornecedorRepositoryAdapter(FornecedorJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Fornecedor salvar(Fornecedor fornecedor) {
        return jpa.save(FornecedorEntity.de(fornecedor)).paraDominio();
    }

    @Override
    public Optional<Fornecedor> buscarPorId(Long id) {
        return jpa.findById(id).map(FornecedorEntity::paraDominio);
    }

    @Override
    public List<Fornecedor> listarTodos() {
        return jpa.findAllByOrderByNomeAsc().stream().map(FornecedorEntity::paraDominio).toList();
    }

    @Override
    public void excluir(Long id) {
        jpa.deleteById(id);
    }
}
