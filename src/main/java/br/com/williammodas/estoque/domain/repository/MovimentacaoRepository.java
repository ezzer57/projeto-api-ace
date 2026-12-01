package br.com.williammodas.estoque.domain.repository;

import br.com.williammodas.estoque.domain.model.Movimentacao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface MovimentacaoRepository {

    Movimentacao salvar(Movimentacao movimentacao);

    List<Movimentacao> listarPorVariacao(Long variacaoId);

    List<Movimentacao> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim);

    /** IDs das variações que tiveram ao menos uma saída por venda desde a data informada. */
    Set<Long> variacoesVendidasDesde(LocalDateTime desde);
}
