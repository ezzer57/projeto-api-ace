package br.com.williammodas.estoque.application.service;

import br.com.williammodas.estoque.application.comando.Comandos.DadosProduto;
import br.com.williammodas.estoque.application.consulta.Consultas.ProdutoDetalhado;
import br.com.williammodas.estoque.domain.exception.RecursoNaoEncontradoException;
import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.repository.CategoriaRepository;
import br.com.williammodas.estoque.domain.repository.FornecedorRepository;
import br.com.williammodas.estoque.domain.repository.ProdutoRepository;
import br.com.williammodas.estoque.domain.repository.VariacaoRepository;

import java.util.List;

/** Casos de uso de produto (RF03). */
public class ProdutoService {

    private final ProdutoRepository produtos;
    private final VariacaoRepository variacoes;
    private final CategoriaRepository categorias;
    private final FornecedorRepository fornecedores;

    public ProdutoService(ProdutoRepository produtos, VariacaoRepository variacoes,
                          CategoriaRepository categorias, FornecedorRepository fornecedores) {
        this.produtos = produtos;
        this.variacoes = variacoes;
        this.categorias = categorias;
        this.fornecedores = fornecedores;
    }

    public List<Produto> listar(Long categoriaId, String nome) {
        String filtroNome = (nome == null || nome.isBlank()) ? null : nome.trim();
        return produtos.listar(categoriaId, filtroNome);
    }

    public Produto buscar(Long id) {
        return produtos.buscarPorId(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Produto", id));
    }

    public ProdutoDetalhado detalhar(Long id) {
        Produto produto = buscar(id);
        return new ProdutoDetalhado(produto, variacoes.listarPorProduto(id));
    }

    public Produto criar(DadosProduto dados) {
        validarReferencias(dados);
        Produto novo = Produto.novo(dados.nome(), dados.descricao(), dados.categoriaId(), dados.fornecedorId(),
                dados.precoCusto(), dados.precoVenda());
        return produtos.salvar(novo);
    }

    public Produto atualizar(Long id, DadosProduto dados) {
        Produto produto = buscar(id);
        validarReferencias(dados);
        produto.atualizar(dados.nome(), dados.descricao(), dados.categoriaId(), dados.fornecedorId(),
                dados.precoCusto(), dados.precoVenda());
        return produtos.salvar(produto);
    }

    public Produto desativar(Long id) {
        Produto produto = buscar(id);
        produto.desativar();
        return produtos.salvar(produto);
    }

    public Produto reativar(Long id) {
        Produto produto = buscar(id);
        produto.reativar();
        return produtos.salvar(produto);
    }

    private void validarReferencias(DadosProduto dados) {
        if (dados.categoriaId() != null && categorias.buscarPorId(dados.categoriaId()).isEmpty()) {
            throw RecursoNaoEncontradoException.de("Categoria", dados.categoriaId());
        }
        if (dados.fornecedorId() != null && fornecedores.buscarPorId(dados.fornecedorId()).isEmpty()) {
            throw RecursoNaoEncontradoException.de("Fornecedor", dados.fornecedorId());
        }
    }
}
