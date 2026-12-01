package br.com.williammodas.estoque.domain.movimentacao;

import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.model.TipoMovimentacao;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Fábrica/registro de estratégias: devolve a {@link RegraDeMovimentacao} certa para cada tipo.
 * GRASP Polymorphism + Indirection: o caso de uso não conhece as regras concretas.
 */
public class CatalogoDeRegras {

    private final Map<TipoMovimentacao, RegraDeMovimentacao> regras = new EnumMap<>(TipoMovimentacao.class);

    public CatalogoDeRegras(List<RegraDeMovimentacao> regrasDisponiveis) {
        for (RegraDeMovimentacao regra : regrasDisponiveis) {
            if (regras.putIfAbsent(regra.tipo(), regra) != null) {
                throw new IllegalStateException("Regra duplicada para o tipo " + regra.tipo());
            }
        }
    }

    public static CatalogoDeRegras padrao() {
        return new CatalogoDeRegras(List.of(
                new Regras.EntradaPorCompra(),
                new Regras.SaidaPorVenda(),
                new Regras.DevolucaoDeCliente(),
                new Regras.SaidaPorPerda(),
                new Regras.AjusteDeInventario()));
    }

    public RegraDeMovimentacao para(TipoMovimentacao tipo) {
        RegraDeMovimentacao regra = regras.get(tipo);
        if (regra == null) {
            throw new RegraDeNegocioException("Tipo de movimentação não suportado: " + tipo);
        }
        return regra;
    }
}
