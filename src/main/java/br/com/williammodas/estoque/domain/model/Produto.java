package br.com.williammodas.estoque.domain.model;

import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.shared.Validacoes;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Produto do catálogo (ex.: "Camisa Polo Piquet"). O saldo fica nas {@link Variacao}s.
 *
 * <p>GRASP Information Expert: o produto calcula a própria margem.
 * GRASP Creator: o produto cria suas variações.</p>
 */
public class Produto {

    private final Long id;
    private String nome;
    private String descricao;
    private Long categoriaId;
    private Long fornecedorId;
    private BigDecimal precoCusto;
    private BigDecimal precoVenda;
    private boolean ativo;

    public Produto(Long id, String nome, String descricao, Long categoriaId, Long fornecedorId,
                   BigDecimal precoCusto, BigDecimal precoVenda, boolean ativo) {
        this.id = id;
        this.ativo = ativo;
        atualizar(nome, descricao, categoriaId, fornecedorId, precoCusto, precoVenda);
    }

    public static Produto novo(String nome, String descricao, Long categoriaId, Long fornecedorId,
                               BigDecimal precoCusto, BigDecimal precoVenda) {
        return new Produto(null, nome, descricao, categoriaId, fornecedorId, precoCusto, precoVenda, true);
    }

    public void atualizar(String nome, String descricao, Long categoriaId, Long fornecedorId,
                          BigDecimal precoCusto, BigDecimal precoVenda) {
        this.nome = Validacoes.textoObrigatorio(nome, "nome", 120);
        this.descricao = Validacoes.textoOpcional(descricao, "descricao", 500);
        this.categoriaId = Validacoes.obrigatorio(categoriaId, "categoriaId");
        this.fornecedorId = fornecedorId;
        this.precoCusto = Validacoes.valorNaoNegativo(precoCusto, "precoCusto").setScale(2, RoundingMode.HALF_UP);
        this.precoVenda = Validacoes.valorPositivo(precoVenda, "precoVenda").setScale(2, RoundingMode.HALF_UP);
    }

    /** Margem sobre o preço de venda, em %. Ex.: custo 40, venda 100 → 60,00. */
    public BigDecimal margemPercentual() {
        return precoVenda.subtract(precoCusto)
                .multiply(BigDecimal.valueOf(100))
                .divide(precoVenda, 2, RoundingMode.HALF_UP);
    }

    /** RN08 — produto desativado não recebe novas variações. */
    public Variacao criarVariacao(String tamanho, String cor, int estoqueMinimo) {
        if (id == null) {
            throw new IllegalStateException("O produto precisa estar salvo antes de receber variações.");
        }
        if (!ativo) {
            throw new RegraDeNegocioException("Produto desativado não pode receber novas variações.");
        }
        return Variacao.nova(id, tamanho, cor, estoqueMinimo);
    }

    public void desativar() {
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public Long getFornecedorId() {
        return fornecedorId;
    }

    public BigDecimal getPrecoCusto() {
        return precoCusto;
    }

    public BigDecimal getPrecoVenda() {
        return precoVenda;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
