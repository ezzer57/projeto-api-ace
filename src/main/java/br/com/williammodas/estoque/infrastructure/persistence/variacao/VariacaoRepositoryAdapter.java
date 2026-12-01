package br.com.williammodas.estoque.infrastructure.persistence.variacao;

import br.com.williammodas.estoque.domain.model.Variacao;
import br.com.williammodas.estoque.domain.repository.VariacaoRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class VariacaoRepositoryAdapter implements VariacaoRepository {

    private final VariacaoJpaRepository jpa;

    public VariacaoRepositoryAdapter(VariacaoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Variacao salvar(Variacao variacao) {
        return jpa.save(VariacaoEntity.de(variacao)).paraDominio();
    }

    @Override
    public Optional<Variacao> buscarPorId(Long id) {
        return jpa.findById(id).map(VariacaoEntity::paraDominio);
    }

    @Override
    public Optional<Variacao> buscarPorIdParaAtualizacao(Long id) {
        return jpa.buscarParaAtualizacao(id).map(VariacaoEntity::paraDominio);
    }

    @Override
    public Optional<Variacao> buscarPorSku(String sku) {
        return jpa.findBySku(sku).map(VariacaoEntity::paraDominio);
    }

    @Override
    public List<Variacao> listarPorProduto(Long produtoId) {
        return jpa.findByProdutoIdOrderByIdAsc(produtoId).stream().map(VariacaoEntity::paraDominio).toList();
    }

    @Override
    public List<Variacao> listarComEstoqueBaixo() {
        return jpa.buscarComEstoqueBaixo().stream().map(VariacaoEntity::paraDominio).toList();
    }

    @Override
    public List<Variacao> listarComSaldo() {
        return jpa.findByQuantidadeGreaterThanOrderByIdAsc(0).stream().map(VariacaoEntity::paraDominio).toList();
    }

    @Override
    public List<Variacao> listarTodas() {
        return jpa.findAllByOrderByIdAsc().stream().map(VariacaoEntity::paraDominio).toList();
    }
}
