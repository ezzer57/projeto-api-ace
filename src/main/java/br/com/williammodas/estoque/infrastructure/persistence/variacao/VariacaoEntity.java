package br.com.williammodas.estoque.infrastructure.persistence.variacao;

import br.com.williammodas.estoque.domain.model.Variacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "variacao")
public class VariacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "produto_id", nullable = false)
    Long produtoId;

    @Column(nullable = false, length = 60, unique = true)
    String sku;

    @Column(nullable = false, length = 10)
    String tamanho;

    @Column(nullable = false, length = 30)
    String cor;

    @Column(nullable = false)
    int quantidade;

    @Column(name = "estoque_minimo", nullable = false)
    int estoqueMinimo;

    protected VariacaoEntity() {
    }

    static VariacaoEntity de(Variacao v) {
        VariacaoEntity e = new VariacaoEntity();
        e.id = v.getId();
        e.produtoId = v.getProdutoId();
        e.sku = v.getSku();
        e.tamanho = v.getTamanho();
        e.cor = v.getCor();
        e.quantidade = v.getQuantidade();
        e.estoqueMinimo = v.getEstoqueMinimo();
        return e;
    }

    Variacao paraDominio() {
        return new Variacao(id, produtoId, sku, tamanho, cor, quantidade, estoqueMinimo);
    }
}
