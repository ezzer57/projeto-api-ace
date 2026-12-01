package br.com.williammodas.estoque.application.service;

import br.com.williammodas.estoque.domain.exception.RecursoNaoEncontradoException;
import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.Categoria;
import br.com.williammodas.estoque.domain.repository.CategoriaRepository;
import br.com.williammodas.estoque.domain.repository.ProdutoRepository;

import java.util.List;

/** Casos de uso de categoria (RF01). */
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final ProdutoRepository produtos;

    public CategoriaService(CategoriaRepository categorias, ProdutoRepository produtos) {
        this.categorias = categorias;
        this.produtos = produtos;
    }

    public List<Categoria> listar() {
        return categorias.listarTodas();
    }

    public Categoria buscar(Long id) {
        return categorias.buscarPorId(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Categoria", id));
    }

    public Categoria criar(String nome) {
        Categoria nova = Categoria.nova(nome);
        garantirNomeUnico(nova.getNome());
        return categorias.salvar(nova);
    }

    public Categoria renomear(Long id, String nome) {
        Categoria categoria = buscar(id);
        String nomeAnterior = categoria.getNome();
        categoria.renomear(nome);
        if (!nomeAnterior.equalsIgnoreCase(categoria.getNome())) {
            garantirNomeUnico(categoria.getNome());
        }
        return categorias.salvar(categoria);
    }

    /** RN09. */
    public void excluir(Long id) {
        buscar(id);
        if (produtos.existeComCategoria(id)) {
            throw new RegraDeNegocioException("Categoria possui produtos vinculados e não pode ser excluída.");
        }
        categorias.excluir(id);
    }

    private void garantirNomeUnico(String nome) {
        if (categorias.existePorNome(nome)) {
            throw new RegraDeNegocioException("Já existe uma categoria chamada '" + nome + "'.");
        }
    }
}
