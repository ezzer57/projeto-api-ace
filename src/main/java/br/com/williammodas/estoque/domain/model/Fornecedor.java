package br.com.williammodas.estoque.domain.model;

import br.com.williammodas.estoque.domain.exception.RegraDeNegocioException;
import br.com.williammodas.estoque.domain.shared.Validacoes;

/** Fornecedor de peças da loja. */
public class Fornecedor {

    private final Long id;
    private String nome;
    private String cnpj;
    private String telefone;
    private String email;

    public Fornecedor(Long id, String nome, String cnpj, String telefone, String email) {
        this.id = id;
        atualizar(nome, cnpj, telefone, email);
    }

    public static Fornecedor novo(String nome, String cnpj, String telefone, String email) {
        return new Fornecedor(null, nome, cnpj, telefone, email);
    }

    public void atualizar(String nome, String cnpj, String telefone, String email) {
        this.nome = Validacoes.textoObrigatorio(nome, "nome", 120);
        this.cnpj = normalizarCnpj(cnpj);
        this.telefone = Validacoes.textoOpcional(telefone, "telefone", 20);
        this.email = Validacoes.textoOpcional(email, "email", 120);
    }

    /** Guarda só os dígitos; o CNPJ é opcional (fornecedores pequenos às vezes são pessoa física). */
    private static String normalizarCnpj(String cnpj) {
        if (cnpj == null || cnpj.isBlank()) {
            return null;
        }
        String digitos = cnpj.replaceAll("\\D", "");
        if (digitos.length() != 14) {
            throw new RegraDeNegocioException("CNPJ deve ter 14 dígitos.");
        }
        return digitos;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }
}
