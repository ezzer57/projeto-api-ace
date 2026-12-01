package br.com.williammodas.estoque.web.dto;

import br.com.williammodas.estoque.application.consulta.Consultas.ProdutoDetalhado;
import br.com.williammodas.estoque.domain.model.Categoria;
import br.com.williammodas.estoque.domain.model.Fornecedor;
import br.com.williammodas.estoque.domain.model.Movimentacao;
import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import br.com.williammodas.estoque.domain.model.Variacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Corpos de resposta HTTP. O domínio nunca é serializado diretamente. */
public final class Respostas {

    private Respostas() {
    }

    public record CategoriaResponse(Long id, String nome) {
        public static CategoriaResponse de(Categoria c) {
            return new CategoriaResponse(c.getId(), c.getNome());
        }
    }

    public record FornecedorResponse(Long id, String nome, String cnpj, String telefone, String email) {
        public static FornecedorResponse de(Fornecedor f) {
            return new FornecedorResponse(f.getId(), f.getNome(), f.getCnpj(), f.getTelefone(), f.getEmail());
        }
    }

    public record ProdutoResponse(Long id, String nome, String descricao, Long categoriaId, Long fornecedorId,
                                  BigDecimal precoCusto, BigDecimal precoVenda, BigDecimal margemPercentual,
                                  boolean ativo) {
        public static ProdutoResponse de(Produto p) {
            return new ProdutoResponse(p.getId(), p.getNome(), p.getDescricao(), p.getCategoriaId(),
                    p.getFornecedorId(), p.getPrecoCusto(), p.getPrecoVenda(), p.margemPercentual(), p.isAtivo());
        }
    }

    public record VariacaoResponse(Long id, Long produtoId, String sku, String tamanho, String cor,
                                   int quantidade, int estoqueMinimo, boolean estoqueBaixo) {
        public static VariacaoResponse de(Variacao v) {
            return new VariacaoResponse(v.getId(), v.getProdutoId(), v.getSku(), v.getTamanho(), v.getCor(),
                    v.getQuantidade(), v.getEstoqueMinimo(), v.isEstoqueBaixo());
        }
    }

    public record ProdutoDetalheResponse(ProdutoResponse produto, int totalEmEstoque,
                                         List<VariacaoResponse> variacoes) {
        public static ProdutoDetalheResponse de(ProdutoDetalhado d) {
            return new ProdutoDetalheResponse(ProdutoResponse.de(d.produto()), d.totalEmEstoque(),
                    d.variacoes().stream().map(VariacaoResponse::de).toList());
        }
    }

    public record MovimentacaoResponse(Long id, Long variacaoId, TipoMovimentacao tipo, String descricaoTipo,
                                       int quantidade, int saldoAnterior, int saldoPosterior,
                                       String motivo, String responsavel, LocalDateTime dataHora) {
        public static MovimentacaoResponse de(Movimentacao m) {
            return new MovimentacaoResponse(m.id(), m.variacaoId(), m.tipo(), m.tipo().getDescricao(),
                    m.quantidade(), m.saldoAnterior(), m.saldoPosterior(), m.motivo(), m.responsavel(),
                    m.dataHora());
        }
    }
}
