package br.com.williammodas.estoque.domain.model;

import br.com.williammodas.estoque.domain.exception.EstoqueInsuficienteException;
import br.com.williammodas.estoque.domain.shared.Validacoes;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Item físico de estoque: um produto em um tamanho e uma cor (ex.: Camisa Polo / M / Azul).
 * É a raiz de agregado que guarda o saldo. Só muda de saldo pelos métodos abaixo,
 * que protegem as regras RN01 e RN03.
 */
public class Variacao {

    private final Long id;
    private final Long produtoId;
    private final String sku;
    private final String tamanho;
    private final String cor;
    private int quantidade;
    private int estoqueMinimo;

    public Variacao(Long id, Long produtoId, String sku, String tamanho, String cor,
                    int quantidade, int estoqueMinimo) {
        this.id = id;
        this.produtoId = Validacoes.obrigatorio(produtoId, "produtoId");
        this.sku = Validacoes.textoObrigatorio(sku, "sku", 60);
        this.tamanho = Validacoes.textoObrigatorio(tamanho, "tamanho", 10);
        this.cor = Validacoes.textoObrigatorio(cor, "cor", 30);
        this.quantidade = Validacoes.quantidadeNaoNegativa(quantidade, "quantidade");
        this.estoqueMinimo = Validacoes.quantidadeNaoNegativa(estoqueMinimo, "estoqueMinimo");
    }

    /** Use {@link Produto#criarVariacao} — ele é o criador (GRASP Creator). */
    static Variacao nova(Long produtoId, String tamanho, String cor, int estoqueMinimo) {
        String tamanhoNormalizado = Validacoes.textoObrigatorio(tamanho, "tamanho", 10).toUpperCase(Locale.ROOT);
        String corNormalizada = Validacoes.textoObrigatorio(cor, "cor", 30);
        return new Variacao(null, produtoId, gerarSku(produtoId, tamanhoNormalizado, corNormalizada),
                tamanhoNormalizado, corNormalizada, 0, estoqueMinimo);
    }

    /** Ex.: produto 12, tamanho M, cor "Azul Marinho" → WM12-M-AZULMARINHO. */
    static String gerarSku(Long produtoId, String tamanho, String cor) {
        String corSemAcento = Normalizer.normalize(cor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z0-9]", "")
                .toUpperCase(Locale.ROOT);
        String tamanhoLimpo = tamanho.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        return "WM" + produtoId + "-" + tamanhoLimpo + "-" + corSemAcento;
    }

    public void entrar(int quantidade) {
        Validacoes.quantidadePositiva(quantidade);
        this.quantidade += quantidade;
    }

    /** RN01 — não deixa o saldo ficar negativo. */
    public void retirar(int quantidade) {
        Validacoes.quantidadePositiva(quantidade);
        if (quantidade > this.quantidade) {
            throw new EstoqueInsuficienteException(sku, this.quantidade, quantidade);
        }
        this.quantidade -= quantidade;
    }

    /** RN03 — inventário: o saldo passa a ser o que foi contado na prateleira. */
    public void ajustarPara(int quantidadeContada) {
        this.quantidade = Validacoes.quantidadeNaoNegativa(quantidadeContada, "quantidade");
    }

    public void definirEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = Validacoes.quantidadeNaoNegativa(estoqueMinimo, "estoqueMinimo");
    }

    /** RN06. */
    public boolean isEstoqueBaixo() {
        return quantidade <= estoqueMinimo;
    }

    /** RN06 — completa até 2× o estoque mínimo (pelo menos 1 peça quando está baixo). */
    public int sugestaoDeReposicao() {
        if (!isEstoqueBaixo()) {
            return 0;
        }
        return Math.max(1, estoqueMinimo * 2 - quantidade);
    }

    public boolean mesmaGrade(String tamanho, String cor) {
        return this.tamanho.equalsIgnoreCase(tamanho.trim()) && this.cor.equalsIgnoreCase(cor.trim());
    }

    public Long getId() {
        return id;
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public String getSku() {
        return sku;
    }

    public String getTamanho() {
        return tamanho;
    }

    public String getCor() {
        return cor;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }
}
