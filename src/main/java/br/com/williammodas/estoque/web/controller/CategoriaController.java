package br.com.williammodas.estoque.web.controller;

import br.com.williammodas.estoque.application.service.CategoriaService;
import br.com.williammodas.estoque.domain.model.Categoria;
import br.com.williammodas.estoque.web.dto.Requisicoes.CategoriaRequest;
import br.com.williammodas.estoque.web.dto.Respostas.CategoriaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Tag(name = "Categorias")
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @Operation(summary = "Lista as categorias em ordem alfabética")
    @GetMapping
    public List<CategoriaResponse> listar() {
        return service.listar().stream().map(CategoriaResponse::de).toList();
    }

    @Operation(summary = "Consulta uma categoria")
    @GetMapping("/{id}")
    public CategoriaResponse buscar(@PathVariable Long id) {
        return CategoriaResponse.de(service.buscar(id));
    }

    @Operation(summary = "Cadastra uma categoria")
    @PostMapping
    public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest requisicao) {
        Categoria criada = service.criar(requisicao.nome());
        URI local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criada.getId()).toUri();
        return ResponseEntity.created(local).body(CategoriaResponse.de(criada));
    }

    @Operation(summary = "Renomeia uma categoria")
    @PutMapping("/{id}")
    public CategoriaResponse renomear(@PathVariable Long id, @Valid @RequestBody CategoriaRequest requisicao) {
        return CategoriaResponse.de(service.renomear(id, requisicao.nome()));
    }

    @Operation(summary = "Exclui uma categoria sem produtos vinculados")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
