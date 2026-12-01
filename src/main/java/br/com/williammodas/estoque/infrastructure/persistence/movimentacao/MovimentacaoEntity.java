package br.com.williammodas.estoque.infrastructure.persistence.movimentacao;

import br.com.williammodas.estoque.domain.model.Movimentacao;
import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacao")
public class MovimentacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "variacao_id", nullable = false)
    Long variacaoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    TipoMovimentacao tipo;

    @Column(nullable = false)
    int quantidade;

    @Column(name = "saldo_anterior", nullable = false)
    int saldoAnterior;

    @Column(name = "saldo_posterior", nullable = false)
    int saldoPosterior;

    @Column(length = 255)
    String motivo;

    @Column(length = 80)
    String responsavel;

    @Column(name = "data_hora", nullable = false)
    LocalDateTime dataHora;

    protected MovimentacaoEntity() {
    }

    static MovimentacaoEntity de(Movimentacao m) {
        MovimentacaoEntity e = new MovimentacaoEntity();
        e.id = m.id();
        e.variacaoId = m.variacaoId();
        e.tipo = m.tipo();
        e.quantidade = m.quantidade();
        e.saldoAnterior = m.saldoAnterior();
        e.saldoPosterior = m.saldoPosterior();
        e.motivo = m.motivo();
        e.responsavel = m.responsavel();
        e.dataHora = m.dataHora();
        return e;
    }

    Movimentacao paraDominio() {
        return new Movimentacao(id, variacaoId, tipo, quantidade, saldoAnterior, saldoPosterior,
                motivo, responsavel, dataHora);
    }
}
