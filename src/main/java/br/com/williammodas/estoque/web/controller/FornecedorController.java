package br.com.williammodas.estoque.web.controller;

import br.com.williammodas.estoque.application.service.FornecedorService;
import br.com.williammodas.estoque.domain.model.Fornecedor;
import br.com.williammodas.estoque.web.dto.Requisicoes.FornecedorRequest;
import br.com.williammodas.estoque.web.dto.Respostas.FornecedorResponse;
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

@Tag(name = "Fornecedores")
@RestController
@RequestMapping("/api/fornecedores")
public class FornecedorController {

    private final FornecedorService service;

    public FornecedorController(FornecedorService service) {
        this.service = service;
    }

    @Operation(summary = "Lista os fornecedores")
    @GetMapping
    public List<FornecedorResponse> listar() {
        return service.listar().stream().map(FornecedorResponse::de).toList();
    }

    @Operation(summary = "Consulta um fornecedor")
    @GetMapping("/{id}")
    public FornecedorResponse buscar(@PathVariable Long id) {
        return FornecedorResponse.de(service.buscar(id));
    }

    @Operation(summary = "Cadastra um fornecedor")
    @PostMapping
    public ResponseEntity<FornecedorResponse> criar(@Valid @RequestBody FornecedorRequest requisicao) {
        Fornecedor criado = service.criar(requisicao.paraComando());
        URI local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(local).body(FornecedorResponse.de(criado));
    }

    @Operation(summary = "Atualiza um fornecedor")
    @PutMapping("/{id}")
    public FornecedorResponse atualizar(@PathVariable Long id, @Valid @RequestBody FornecedorRequest requisicao) {
        return FornecedorResponse.de(service.atualizar(id, requisicao.paraComando()));
    }

    @Operation(summary = "Exclui um fornecedor sem produtos vinculados")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
