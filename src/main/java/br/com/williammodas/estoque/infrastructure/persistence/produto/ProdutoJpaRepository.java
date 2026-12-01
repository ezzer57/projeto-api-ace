package br.com.williammodas.estoque.infrastructure.persistence.produto;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProdutoJpaRepository extends JpaRepository<ProdutoEntity, Long> {

    List<ProdutoEntity> findAllByOrderByNomeAsc();

    List<ProdutoEntity> findByCategoriaIdOrderByNomeAsc(Long categoriaId);

    List<ProdutoEntity> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    List<ProdutoEntity> findByCategoriaIdAndNomeContainingIgnoreCaseOrderByNomeAsc(Long categoriaId, String nome);

    boolean existsByCategoriaId(Long categoriaId);

    boolean existsByFornecedorId(Long fornecedorId);
}
