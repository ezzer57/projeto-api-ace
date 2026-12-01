package br.com.williammodas.estoque.domain.event;

import java.time.LocalDateTime;

/** Evento de domínio (RF11): uma movimentação deixou a variação com estoque baixo. */
public record EstoqueBaixoEvent(
        Long variacaoId,
        String sku,
        int quantidadeAtual,
        int estoqueMinimo,
        LocalDateTime ocorridoEm) {
}
