package br.com.williammodas.estoque.infrastructure.persistence.fornecedor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FornecedorJpaRepository extends JpaRepository<FornecedorEntity, Long> {

    List<FornecedorEntity> findAllByOrderByNomeAsc();
}
