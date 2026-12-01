package br.com.williammodas.estoque.infrastructure.persistence.movimentacao;

import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimentacaoJpaRepository extends JpaRepository<MovimentacaoEntity, Long> {

    List<MovimentacaoEntity> findByVariacaoIdOrderByDataHoraDescIdDesc(Long variacaoId);

    List<MovimentacaoEntity> findByDataHoraBetweenOrderByDataHoraDescIdDesc(LocalDateTime inicio, LocalDateTime fim);

    @Query("select distinct m.variacaoId from MovimentacaoEntity m where m.tipo = :tipo and m.dataHora >= :desde")
    List<Long> variacoesComMovimentoDesde(@Param("tipo") TipoMovimentacao tipo, @Param("desde") LocalDateTime desde);
}
