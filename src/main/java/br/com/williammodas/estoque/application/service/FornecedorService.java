package br.com.williammodas.estoque.application.service;

import br.com.williammodas.estoque.application.comando.Comandos.DadosFornecedor;
import br.com.williammodas.estoque.domain.exception.RecursoNaoEncontradoException;
import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.Fornecedor;
import br.com.williammodas.estoque.domain.repository.FornecedorRepository;
import br.com.williammodas.estoque.domain.repository.ProdutoRepository;

import java.util.List;

/** Casos de uso de fornecedor (RF02). */
public class FornecedorService {

    private final FornecedorRepository fornecedores;
    private final ProdutoRepository produtos;

    public FornecedorService(FornecedorRepository fornecedores, ProdutoRepository produtos) {
        this.fornecedores = fornecedores;
        this.produtos = produtos;
    }

    public List<Fornecedor> listar() {
        return fornecedores.listarTodos();
    }

    public Fornecedor buscar(Long id) {
        return fornecedores.buscarPorId(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Fornecedor", id));
    }

    public Fornecedor criar(DadosFornecedor dados) {
        return fornecedores.salvar(Fornecedor.novo(dados.nome(), dados.cnpj(), dados.telefone(), dados.email()));
    }

    public Fornecedor atualizar(Long id, DadosFornecedor dados) {
        Fornecedor fornecedor = buscar(id);
        fornecedor.atualizar(dados.nome(), dados.cnpj(), dados.telefone(), dados.email());
        return fornecedores.salvar(fornecedor);
    }

    /** RN09. */
    public void excluir(Long id) {
        buscar(id);
        if (produtos.existeComFornecedor(id)) {
            throw new RegraDeNegocioException("Fornecedor possui produtos vinculados e não pode ser excluído.");
        }
        fornecedores.excluir(id);
    }
}
