package br.com.williammodas.estoque.application.service;

import br.com.williammodas.estoque.application.comando.Comandos.RegistrarMovimentacao;
import br.com.williammodas.estoque.application.port.ExecutorTransacional;
import br.com.williammodas.estoque.application.port.PublicadorDeEventos;
import br.com.williammodas.estoque.domain.event.EstoqueBaixoEvent;
import br.com.williammodas.estoque.domain.exception.RecursoNaoEncontradoException;
import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.Movimentacao;
import br.com.williammodas.estoque.domain.model.Variacao;
import br.com.williammodas.estoque.domain.movimentacao.CatalogoDeRegras;
import br.com.williammodas.estoque.domain.movimentacao.RegraDeMovimentacao;
import br.com.williammodas.estoque.domain.repository.MovimentacaoRepository;
import br.com.williammodas.estoque.domain.repository.VariacaoRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Caso de uso central do MVP (RF06, RF07, RF11).
 * GRASP Controller: coordena o fluxo, mas delega a regra à Strategy e o saldo à Variacao.
 */
public class MovimentacaoService {

    private final VariacaoRepository variacoes;
    private final MovimentacaoRepository movimentacoes;
    private final CatalogoDeRegras catalogo;
    private final PublicadorDeEventos eventos;
    private final ExecutorTransacional transacao;
    private final Clock relogio;

    public MovimentacaoService(VariacaoRepository variacoes, MovimentacaoRepository movimentacoes,
                               CatalogoDeRegras catalogo, PublicadorDeEventos eventos,
                               ExecutorTransacional transacao, Clock relogio) {
        this.variacoes = variacoes;
        this.movimentacoes = movimentacoes;
        this.catalogo = catalogo;
        this.eventos = eventos;
        this.transacao = transacao;
        this.relogio = relogio;
    }

    public Movimentacao registrar(RegistrarMovimentacao comando) {
        if (comando.tipo() == null) {
            throw new RegraDeNegocioException("O campo 'tipo' é obrigatório.");
        }
        return transacao.executar(() -> {
            Variacao variacao = variacoes.buscarPorIdParaAtualizacao(comando.variacaoId())
                    .orElseThrow(() -> RecursoNaoEncontradoException.de("Variação", comando.variacaoId()));

            int saldoAnterior = variacao.getQuantidade();
            RegraDeMovimentacao regra = catalogo.para(comando.tipo());
            regra.aplicar(variacao, comando.quantidade(), comando.motivo());
            variacoes.salvar(variacao);

            LocalDateTime agora = LocalDateTime.now(relogio);
            Movimentacao registrada = movimentacoes.salvar(Movimentacao.registrar(
                    variacao.getId(), comando.tipo(), saldoAnterior, variacao.getQuantidade(),
                    comando.motivo(), comando.responsavel(), agora));

            if (variacao.isEstoqueBaixo()) {
                eventos.publicar(new EstoqueBaixoEvent(variacao.getId(), variacao.getSku(),
                        variacao.getQuantidade(), variacao.getEstoqueMinimo(), agora));
            }
            return registrada;
        });
    }

    public List<Movimentacao> historicoDaVariacao(Long variacaoId) {
        if (variacoes.buscarPorId(variacaoId).isEmpty()) {
            throw RecursoNaoEncontradoException.de("Variação", variacaoId);
        }
        return movimentacoes.listarPorVariacao(variacaoId);
    }

    public List<Movimentacao> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new RegraDeNegocioException("Informe um período válido: 'inicio' deve ser anterior a 'fim'.");
        }
        return movimentacoes.listarPorPeriodo(inicio, fim);
    }
}
