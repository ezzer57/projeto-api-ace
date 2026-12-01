package br.com.williammodas.estoque.application.service;

import br.com.williammodas.estoque.application.comando.Comandos.DadosVariacao;
import br.com.williammodas.estoque.application.port.ExecutorTransacional;
import br.com.williammodas.estoque.domain.exception.RecursoNaoEncontradoException;
import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.model.Variacao;
import br.com.williammodas.estoque.domain.repository.ProdutoRepository;
import br.com.williammodas.estoque.domain.repository.VariacaoRepository;

import java.util.List;
import java.util.Locale;

/** Casos de uso de variação/grade (RF04, RF05). */
public class VariacaoService {

    private final VariacaoRepository variacoes;
    private final ProdutoRepository produtos;
    private final ExecutorTransacional transacao;

    public VariacaoService(VariacaoRepository variacoes, ProdutoRepository produtos, ExecutorTransacional transacao) {
        this.variacoes = variacoes;
        this.produtos = produtos;
        this.transacao = transacao;
    }

    /** RN05 + RN08. A variação nasce com saldo zero; o estoque entra por movimentação. */
    public Variacao adicionar(Long produtoId, DadosVariacao dados) {
        return transacao.executar(() -> {
            Produto produto = produtos.buscarPorId(produtoId)
                    .orElseThrow(() -> RecursoNaoEncontradoException.de("Produto", produtoId));

            Variacao nova = produto.criarVariacao(dados.tamanho(), dados.cor(), dados.estoqueMinimo());

            boolean gradeRepetida = variacoes.listarPorProduto(produtoId).stream()
                    .anyMatch(v -> v.mesmaGrade(nova.getTamanho(), nova.getCor()));
            if (gradeRepetida || variacoes.buscarPorSku(nova.getSku()).isPresent()) {
                throw new RegraDeNegocioException("O produto já possui a variação "
                        + nova.getTamanho() + " / " + nova.getCor() + ".");
            }
            return variacoes.salvar(nova);
        });
    }

    public List<Variacao> listarPorProduto(Long produtoId) {
        if (produtos.buscarPorId(produtoId).isEmpty()) {
            throw RecursoNaoEncontradoException.de("Produto", produtoId);
        }
        return variacoes.listarPorProduto(produtoId);
    }

    public Variacao buscar(Long id) {
        return variacoes.buscarPorId(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Variação", id));
    }

    public Variacao buscarPorSku(String sku) {
        return variacoes.buscarPorSku(sku.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Variação com SKU", sku));
    }

    public Variacao definirEstoqueMinimo(Long id, int estoqueMinimo) {
        return transacao.executar(() -> {
            Variacao variacao = variacoes.buscarPorIdParaAtualizacao(id)
                    .orElseThrow(() -> RecursoNaoEncontradoException.de("Variação", id));
            variacao.definirEstoqueMinimo(estoqueMinimo);
            return variacoes.salvar(variacao);
        });
    }
}
