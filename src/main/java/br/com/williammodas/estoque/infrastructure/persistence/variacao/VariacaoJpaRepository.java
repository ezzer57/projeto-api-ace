package br.com.williammodas.estoque.infrastructure.persistence.variacao;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VariacaoJpaRepository extends JpaRepository<VariacaoEntity, Long> {

    /** SELECT ... FOR UPDATE: duas vendas simultâneas da mesma peça esperam uma pela outra. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from VariacaoEntity v where v.id = :id")
    Optional<VariacaoEntity> buscarParaAtualizacao(@Param("id") Long id);

    Optional<VariacaoEntity> findBySku(String sku);

    List<VariacaoEntity> findByProdutoIdOrderByIdAsc(Long produtoId);

    @Query("select v from VariacaoEntity v where v.quantidade <= v.estoqueMinimo order by v.quantidade asc")
    List<VariacaoEntity> buscarComEstoqueBaixo();

    List<VariacaoEntity> findByQuantidadeGreaterThanOrderByIdAsc(int quantidade);

    List<VariacaoEntity> findAllByOrderByIdAsc();
}
