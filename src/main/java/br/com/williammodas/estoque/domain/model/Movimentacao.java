package br.com.williammodas.estoque.domain.model;

import br.com.williammodas.estoque.domain.shared.Validacoes;

import java.time.LocalDateTime;

/**
 * Registro imutável de uma movimentação (RN04). Nunca é editado nem excluído:
 * é o histórico auditável do estoque.
 *
 * @param quantidade peças movimentadas (diferença absoluta entre saldo anterior e posterior)
 */
public record Movimentacao(
        Long id,
        Long variacaoId,
        TipoMovimentacao tipo,
        int quantidade,
        int saldoAnterior,
        int saldoPosterior,
        String motivo,
        String responsavel,
        LocalDateTime dataHora) {

    public Movimentacao {
        Validacoes.obrigatorio(variacaoId, "variacaoId");
        Validacoes.obrigatorio(tipo, "tipo");
        Validacoes.obrigatorio(dataHora, "dataHora");
        Validacoes.quantidadeNaoNegativa(quantidade, "quantidade");
        Validacoes.quantidadeNaoNegativa(saldoAnterior, "saldoAnterior");
        Validacoes.quantidadeNaoNegativa(saldoPosterior, "saldoPosterior");
        motivo = Validacoes.textoOpcional(motivo, "motivo", 255);
        responsavel = Validacoes.textoOpcional(responsavel, "responsavel", 80);
    }

    public static Movimentacao registrar(Long variacaoId, TipoMovimentacao tipo, int saldoAnterior, int saldoPosterior,
                                         String motivo, String responsavel, LocalDateTime dataHora) {
        return new Movimentacao(null, variacaoId, tipo, Math.abs(saldoPosterior - saldoAnterior),
                saldoAnterior, saldoPosterior, motivo, responsavel, dataHora);
    }
}
