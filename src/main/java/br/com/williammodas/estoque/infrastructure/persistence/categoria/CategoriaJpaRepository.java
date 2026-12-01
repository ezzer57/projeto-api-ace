package br.com.williammodas.estoque.infrastructure.persistence.categoria;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaJpaRepository extends JpaRepository<CategoriaEntity, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    List<CategoriaEntity> findAllByOrderByNomeAsc();
}
