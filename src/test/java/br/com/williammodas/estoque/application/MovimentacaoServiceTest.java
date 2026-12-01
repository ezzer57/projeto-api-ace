package br.com.williammodas.estoque.application;

import br.com.williammodas.estoque.application.comando.Comandos.RegistrarMovimentacao;
import br.com.williammodas.estoque.application.port.PublicadorDeEventos;
import br.com.williammodas.estoque.application.service.MovimentacaoService;
import br.com.williammodas.estoque.domain.event.EstoqueBaixoEvent;
import br.com.williammodas.estoque.domain.exception.EstoqueInsuficienteException;
import br.com.williammodas.estoque.domain.exception.RecursoNaoEncontradoException;
import br.com.williammodas.estoque.domain.model.Movimentacao;
import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import br.com.williammodas.estoque.domain.model.Variacao;
import br.com.williammodas.estoque.domain.movimentacao.CatalogoDeRegras;
import br.com.williammodas.estoque.domain.repository.MovimentacaoRepository;
import br.com.williammodas.estoque.domain.repository.VariacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimentacaoServiceTest {

    @Mock
    VariacaoRepository variacoes;
    @Mock
    MovimentacaoRepository movimentacoes;
    @Mock
    PublicadorDeEventos eventos;

    MovimentacaoService service;

    private final Clock relogio = Clock.fixed(Instant.parse("2026-11-25T15:00:00Z"), ZoneId.of("America/Fortaleza"));

    @BeforeEach
    void setUp() {
        service = new MovimentacaoService(variacoes, movimentacoes, CatalogoDeRegras.padrao(), eventos,
                new SemTransacao(), relogio);
    }

    private Variacao variacao(int saldo, int minimo) {
        return new Variacao(7L, 3L, "WM3-M-FLORAL", "M", "Floral", saldo, minimo);
    }

    @Test
    @DisplayName("Venda baixa o saldo e grava a movimentação com saldo anterior e posterior")
    void vendaBaixaSaldoEGravaHistorico() {
        Variacao v = variacao(10, 2);
        when(variacoes.buscarPorIdParaAtualizacao(7L)).thenReturn(Optional.of(v));
        when(movimentacoes.salvar(any())).thenAnswer(inv -> inv.getArgument(0));

        Movimentacao m = service.registrar(new RegistrarMovimentacao(7L, TipoMovimentacao.SAIDA_VENDA, 3, null, "Ana"));

        assertThat(v.getQuantidade()).isEqualTo(7);
        assertThat(m.saldoAnterior()).isEqualTo(10);
        assertThat(m.saldoPosterior()).isEqualTo(7);
        assertThat(m.quantidade()).isEqualTo(3);
        assertThat(m.responsavel()).isEqualTo("Ana");
        assertThat(m.dataHora()).isEqualTo(LocalDateTime.of(2026, 11, 25, 12, 0));
        verify(variacoes).salvar(v);
        verify(eventos, never()).publicar(any());
    }

    @Test
    @DisplayName("Observer — publica alerta quando a venda deixa o estoque baixo")
    void publicaAlertaDeEstoqueBaixo() {
        Variacao v = variacao(3, 2);
        when(variacoes.buscarPorIdParaAtualizacao(7L)).thenReturn(Optional.of(v));
        when(movimentacoes.salvar(any())).thenAnswer(inv -> inv.getArgument(0));

        service.registrar(new RegistrarMovimentacao(7L, TipoMovimentacao.SAIDA_VENDA, 1, null, null));

        ArgumentCaptor<Object> evento = ArgumentCaptor.forClass(Object.class);
        verify(eventos).publicar(evento.capture());
        assertThat(evento.getValue()).isInstanceOf(EstoqueBaixoEvent.class);
        assertThat(((EstoqueBaixoEvent) evento.getValue()).quantidadeAtual()).isEqualTo(2);
    }

    @Test
    @DisplayName("Ajuste de inventário registra a diferença entre o saldo do sistema e o contado")
    void ajusteRegistraDiferenca() {
        Variacao v = variacao(10, 2);
        when(variacoes.buscarPorIdParaAtualizacao(7L)).thenReturn(Optional.of(v));
        when(movimentacoes.salvar(any())).thenAnswer(inv -> inv.getArgument(0));

        Movimentacao m = service.registrar(
                new RegistrarMovimentacao(7L, TipoMovimentacao.AJUSTE_INVENTARIO, 8, "Contagem de novembro", null));

        assertThat(m.quantidade()).isEqualTo(2);
        assertThat(m.saldoPosterior()).isEqualTo(8);
    }

    @Test
    @DisplayName("Venda sem saldo não grava nada")
    void vendaSemSaldoNaoGrava() {
        when(variacoes.buscarPorIdParaAtualizacao(7L)).thenReturn(Optional.of(variacao(1, 0)));

        assertThatThrownBy(() -> service.registrar(
                new RegistrarMovimentacao(7L, TipoMovimentacao.SAIDA_VENDA, 2, null, null)))
                .isInstanceOf(EstoqueInsuficienteException.class);
        verify(variacoes, never()).salvar(any());
        verify(movimentacoes, never()).salvar(any());
    }

    @Test
    void variacaoInexistenteGera404() {
        when(variacoes.buscarPorIdParaAtualizacao(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registrar(
                new RegistrarMovimentacao(99L, TipoMovimentacao.ENTRADA_COMPRA, 1, null, null)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
