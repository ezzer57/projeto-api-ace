package br.com.williammodas.estoque.infrastructure.persistence.fornecedor;

import br.com.williammodas.estoque.domain.model.Fornecedor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "fornecedor")
public class FornecedorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 120)
    String nome;

    @Column(length = 14)
    String cnpj;

    @Column(length = 20)
    String telefone;

    @Column(length = 120)
    String email;

    protected FornecedorEntity() {
    }

    static FornecedorEntity de(Fornecedor f) {
        FornecedorEntity e = new FornecedorEntity();
        e.id = f.getId();
        e.nome = f.getNome();
        e.cnpj = f.getCnpj();
        e.telefone = f.getTelefone();
        e.email = f.getEmail();
        return e;
    }

    Fornecedor paraDominio() {
        return new Fornecedor(id, nome, cnpj, telefone, email);
    }
}
