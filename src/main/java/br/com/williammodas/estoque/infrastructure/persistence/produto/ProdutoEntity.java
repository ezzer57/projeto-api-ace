package br.com.williammodas.estoque.infrastructure.persistence.produto;

import br.com.williammodas.estoque.domain.model.Produto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Agregados se referenciam por ID (DDD), por isso não há @ManyToOne aqui. */
@Entity
@Table(name = "produto")
public class ProdutoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 120)
    String nome;

    @Column(length = 500)
    String descricao;

    @Column(name = "categoria_id", nullable = false)
    Long categoriaId;

    @Column(name = "fornecedor_id")
    Long fornecedorId;

    @Column(name = "preco_custo", nullable = false, precision = 10, scale = 2)
    BigDecimal precoCusto;

    @Column(name = "preco_venda", nullable = false, precision = 10, scale = 2)
    BigDecimal precoVenda;

    @Column(nullable = false)
    boolean ativo;

    protected ProdutoEntity() {
    }

    static ProdutoEntity de(Produto p) {
        ProdutoEntity e = new ProdutoEntity();
        e.id = p.getId();
        e.nome = p.getNome();
        e.descricao = p.getDescricao();
        e.categoriaId = p.getCategoriaId();
        e.fornecedorId = p.getFornecedorId();
        e.precoCusto = p.getPrecoCusto();
        e.precoVenda = p.getPrecoVenda();
        e.ativo = p.isAtivo();
        return e;
    }

    Produto paraDominio() {
        return new Produto(id, nome, descricao, categoriaId, fornecedorId, precoCusto, precoVenda, ativo);
    }
}
