package br.com.williammodas.estoque.infrastructure.persistence.movimentacao;

import br.com.williammodas.estoque.domain.model.Movimentacao;
import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import br.com.williammodas.estoque.domain.repository.MovimentacaoRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class MovimentacaoRepositoryAdapter implements MovimentacaoRepository {

    private final MovimentacaoJpaRepository jpa;

    public MovimentacaoRepositoryAdapter(MovimentacaoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Movimentacao salvar(Movimentacao movimentacao) {
        return jpa.save(MovimentacaoEntity.de(movimentacao)).paraDominio();
    }

    @Override
    public List<Movimentacao> listarPorVariacao(Long variacaoId) {
        return jpa.findByVariacaoIdOrderByDataHoraDescIdDesc(variacaoId).stream()
                .map(MovimentacaoEntity::paraDominio).toList();
    }

    @Override
    public List<Movimentacao> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return jpa.findByDataHoraBetweenOrderByDataHoraDescIdDesc(inicio, fim).stream()
                .map(MovimentacaoEntity::paraDominio).toList();
    }

    @Override
    public Set<Long> variacoesVendidasDesde(LocalDateTime desde) {
        return new HashSet<>(jpa.variacoesComMovimentoDesde(TipoMovimentacao.SAIDA_VENDA, desde));
    }
}
