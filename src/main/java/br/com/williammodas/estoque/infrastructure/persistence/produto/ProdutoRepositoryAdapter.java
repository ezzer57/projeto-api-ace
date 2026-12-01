package br.com.williammodas.estoque.infrastructure.persistence.produto;

import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.repository.ProdutoRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ProdutoRepositoryAdapter implements ProdutoRepository {

    private final ProdutoJpaRepository jpa;

    public ProdutoRepositoryAdapter(ProdutoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Produto salvar(Produto produto) {
        return jpa.save(ProdutoEntity.de(produto)).paraDominio();
    }

    @Override
    public Optional<Produto> buscarPorId(Long id) {
        return jpa.findById(id).map(ProdutoEntity::paraDominio);
    }

    @Override
    public List<Produto> listar(Long categoriaId, String nomeContem) {
        List<ProdutoEntity> encontrados;
        if (categoriaId != null && nomeContem != null) {
            encontrados = jpa.findByCategoriaIdAndNomeContainingIgnoreCaseOrderByNomeAsc(categoriaId, nomeContem);
        } else if (categoriaId != null) {
            encontrados = jpa.findByCategoriaIdOrderByNomeAsc(categoriaId);
        } else if (nomeContem != null) {
            encontrados = jpa.findByNomeContainingIgnoreCaseOrderByNomeAsc(nomeContem);
        } else {
            encontrados = jpa.findAllByOrderByNomeAsc();
        }
        return encontrados.stream().map(ProdutoEntity::paraDominio).toList();
    }

    @Override
    public List<Produto> listarTodos() {
        return jpa.findAllByOrderByNomeAsc().stream().map(ProdutoEntity::paraDominio).toList();
    }

    @Override
    public boolean existeComCategoria(Long categoriaId) {
        return jpa.existsByCategoriaId(categoriaId);
    }

    @Override
    public boolean existeComFornecedor(Long fornecedorId) {
        return jpa.existsByFornecedorId(fornecedorId);
    }
}
