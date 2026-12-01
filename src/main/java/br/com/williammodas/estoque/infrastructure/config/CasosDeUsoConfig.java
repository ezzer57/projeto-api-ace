package br.com.williammodas.estoque.infrastructure.config;

import br.com.williammodas.estoque.application.port.ExecutorTransacional;
import br.com.williammodas.estoque.application.port.PublicadorDeEventos;
import br.com.williammodas.estoque.application.service.CategoriaService;
import br.com.williammodas.estoque.application.service.FornecedorService;
import br.com.williammodas.estoque.application.service.MovimentacaoService;
import br.com.williammodas.estoque.application.service.ProdutoService;
import br.com.williammodas.estoque.application.service.RelatorioService;
import br.com.williammodas.estoque.application.service.VariacaoService;
import br.com.williammodas.estoque.domain.movimentacao.CatalogoDeRegras;
import br.com.williammodas.estoque.domain.repository.CategoriaRepository;
import br.com.williammodas.estoque.domain.repository.FornecedorRepository;
import br.com.williammodas.estoque.domain.repository.MovimentacaoRepository;
import br.com.williammodas.estoque.domain.repository.ProdutoRepository;
import br.com.williammodas.estoque.domain.repository.VariacaoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Composição da aplicação: único lugar que "conhece" todas as camadas e liga as portas às
 * implementações (injeção de dependência — SOLID DIP). Domínio e aplicação não importam Spring.
 */
@Configuration
public class CasosDeUsoConfig {

    @Bean
    public Clock relogio(@Value("${app.fuso-horario:America/Fortaleza}") String fusoHorario) {
        return Clock.system(ZoneId.of(fusoHorario));
    }

    @Bean
    public CatalogoDeRegras catalogoDeRegras() {
        return CatalogoDeRegras.padrao();
    }

    @Bean
    public CategoriaService categoriaService(CategoriaRepository categorias, ProdutoRepository produtos) {
        return new CategoriaService(categorias, produtos);
    }

    @Bean
    public FornecedorService fornecedorService(FornecedorRepository fornecedores, ProdutoRepository produtos) {
        return new FornecedorService(fornecedores, produtos);
    }

    @Bean
    public ProdutoService produtoService(ProdutoRepository produtos, VariacaoRepository variacoes,
                                         CategoriaRepository categorias, FornecedorRepository fornecedores) {
        return new ProdutoService(produtos, variacoes, categorias, fornecedores);
    }

    @Bean
    public VariacaoService variacaoService(VariacaoRepository variacoes, ProdutoRepository produtos,
                                           ExecutorTransacional transacao) {
        return new VariacaoService(variacoes, produtos, transacao);
    }

    @Bean
    public MovimentacaoService movimentacaoService(VariacaoRepository variacoes, MovimentacaoRepository movimentacoes,
                                                   CatalogoDeRegras catalogo, PublicadorDeEventos eventos,
                                                   ExecutorTransacional transacao, Clock relogio) {
        return new MovimentacaoService(variacoes, movimentacoes, catalogo, eventos, transacao, relogio);
    }

    @Bean
    public RelatorioService relatorioService(VariacaoRepository variacoes, ProdutoRepository produtos,
                                             CategoriaRepository categorias, MovimentacaoRepository movimentacoes,
                                             Clock relogio) {
        return new RelatorioService(variacoes, produtos, categorias, movimentacoes, relogio);
    }
}
