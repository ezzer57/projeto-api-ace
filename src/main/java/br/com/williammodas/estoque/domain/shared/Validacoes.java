package br.com.williammodas.estoque.domain.shared;

import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;

import java.math.BigDecimal;

/** Validações reutilizadas pelas entidades do domínio (sem dependência de framework). */
public final class Validacoes {

    private Validacoes() {
    }

    public static String textoObrigatorio(String valor, String campo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            throw new RegraDeNegocioException("O campo '" + campo + "' é obrigatório.");
        }
        String limpo = valor.trim();
        if (limpo.length() > tamanhoMaximo) {
            throw new RegraDeNegocioException("O campo '" + campo + "' aceita no máximo " + tamanhoMaximo + " caracteres.");
        }
        return limpo;
    }

    public static String textoOpcional(String valor, String campo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return textoObrigatorio(valor, campo, tamanhoMaximo);
    }

    public static <T> T obrigatorio(T valor, String campo) {
        if (valor == null) {
            throw new RegraDeNegocioException("O campo '" + campo + "' é obrigatório.");
        }
        return valor;
    }

    public static BigDecimal valorNaoNegativo(BigDecimal valor, String campo) {
        obrigatorio(valor, campo);
        if (valor.signum() < 0) {
            throw new RegraDeNegocioException("O campo '" + campo + "' não pode ser negativo.");
        }
        return valor;
    }

    public static BigDecimal valorPositivo(BigDecimal valor, String campo) {
        obrigatorio(valor, campo);
        if (valor.signum() <= 0) {
            throw new RegraDeNegocioException("O campo '" + campo + "' deve ser maior que zero.");
        }
        return valor;
    }

    public static int quantidadePositiva(int quantidade) {
        if (quantidade <= 0) {
            throw new RegraDeNegocioException("A quantidade deve ser maior que zero.");
        }
        return quantidade;
    }

    public static int quantidadeNaoNegativa(int quantidade, String campo) {
        if (quantidade < 0) {
            throw new RegraDeNegocioException("O campo '" + campo + "' não pode ser negativo.");
        }
        return quantidade;
    }
}
