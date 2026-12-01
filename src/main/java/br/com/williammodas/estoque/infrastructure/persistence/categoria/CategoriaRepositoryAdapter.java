package br.com.williammodas.estoque.infrastructure.persistence.categoria;

import br.com.williammodas.estoque.domain.model.Categoria;
import br.com.williammodas.estoque.domain.repository.CategoriaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** GoF Adapter: adapta o Spring Data à porta {@link CategoriaRepository} do domínio. */
@Component
public class CategoriaRepositoryAdapter implements CategoriaRepository {

    private final CategoriaJpaRepository jpa;

    public CategoriaRepositoryAdapter(CategoriaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Categoria salvar(Categoria categoria) {
        return jpa.save(CategoriaEntity.de(categoria)).paraDominio();
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        return jpa.findById(id).map(CategoriaEntity::paraDominio);
    }

    @Override
    public List<Categoria> listarTodas() {
        return jpa.findAllByOrderByNomeAsc().stream().map(CategoriaEntity::paraDominio).toList();
    }

    @Override
    public boolean existePorNome(String nome) {
        return jpa.existsByNomeIgnoreCase(nome);
    }

    @Override
    public void excluir(Long id) {
        jpa.deleteById(id);
    }
}
