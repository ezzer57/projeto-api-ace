package br.com.williammodas.estoque.domain.repository;

import br.com.williammodas.estoque.domain.model.Variacao;

import java.util.List;
import java.util.Optional;

public interface VariacaoRepository {

    Variacao salvar(Variacao variacao);

    Optional<Variacao> buscarPorId(Long id);

    /** Busca travando o registro até o fim da transação (RNF06 — evita saldo inconsistente). */
    Optional<Variacao> buscarPorIdParaAtualizacao(Long id);

    Optional<Variacao> buscarPorSku(String sku);

    List<Variacao> listarPorProduto(Long produtoId);

    List<Variacao> listarComEstoqueBaixo();

    List<Variacao> listarComSaldo();

    List<Variacao> listarTodas();
}
