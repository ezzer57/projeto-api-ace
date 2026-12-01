package br.com.williammodas.estoque.domain.model;

import br.com.williammodas.estoque.domain.shared.Validacoes;

/** Agrupamento de produtos (ex.: Camisas, Calças, Vestidos). */
public class Categoria {

    private final Long id;
    private String nome;

    public Categoria(Long id, String nome) {
        this.id = id;
        renomear(nome);
    }

    public static Categoria nova(String nome) {
        return new Categoria(null, nome);
    }

    public void renomear(String nome) {
        this.nome = Validacoes.textoObrigatorio(nome, "nome", 60);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}
