package br.com.williammodas.estoque.infrastructure.persistence.categoria;

import br.com.williammodas.estoque.domain.model.Categoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Modelo de persistência (JPA). Fica separado da entidade de domínio. */
@Entity
@Table(name = "categoria")
public class CategoriaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 60)
    String nome;

    protected CategoriaEntity() {
    }

    static CategoriaEntity de(Categoria categoria) {
        CategoriaEntity e = new CategoriaEntity();
        e.id = categoria.getId();
        e.nome = categoria.getNome();
        return e;
    }

    Categoria paraDominio() {
        return new Categoria(id, nome);
    }
}
