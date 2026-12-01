package br.com.williammodas.estoque.web.controller;

import br.com.williammodas.estoque.application.service.ProdutoService;
import br.com.williammodas.estoque.application.service.VariacaoService;
import br.com.williammodas.estoque.domain.model.Produto;
import br.com.williammodas.estoque.domain.model.Variacao;
import br.com.williammodas.estoque.web.dto.Requisicoes.ProdutoRequest;
import br.com.williammodas.estoque.web.dto.Requisicoes.VariacaoRequest;
import br.com.williammodas.estoque.web.dto.Respostas.ProdutoDetalheResponse;
import br.com.williammodas.estoque.web.dto.Respostas.ProdutoResponse;
import br.com.williammodas.estoque.web.dto.Respostas.VariacaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Tag(name = "Produtos")
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService produtos;
    private final VariacaoService variacoes;

    public ProdutoController(ProdutoService produtos, VariacaoService variacoes) {
        this.produtos = produtos;
        this.variacoes = variacoes;
    }

    @Operation(summary = "Lista produtos, com filtros opcionais por categoria e nome")
    @GetMapping
    public List<ProdutoResponse> listar(@RequestParam(required = false) Long categoriaId,
                                        @RequestParam(required = false) String nome) {
        return produtos.listar(categoriaId, nome).stream().map(ProdutoResponse::de).toList();
    }

    @Operation(summary = "Consulta um produto com toda a sua grade e o total em estoque")
    @GetMapping("/{id}")
    public ProdutoDetalheResponse detalhar(@PathVariable Long id) {
        return ProdutoDetalheResponse.de(produtos.detalhar(id));
    }

    @Operation(summary = "Cadastra um produto")
    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody ProdutoRequest requisicao) {
        Produto criado = produtos.criar(requisicao.paraComando());
        URI local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(local).body(ProdutoResponse.de(criado));
    }

    @Operation(summary = "Atualiza dados e preços de um produto")
    @PutMapping("/{id}")
    public ProdutoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoRequest requisicao) {
        return ProdutoResponse.de(produtos.atualizar(id, requisicao.paraComando()));
    }

    @Operation(summary = "Desativa um produto (sai de linha; o histórico é mantido)")
    @PatchMapping("/{id}/desativar")
    public ProdutoResponse desativar(@PathVariable Long id) {
        return ProdutoResponse.de(produtos.desativar(id));
    }

    @Operation(summary = "Reativa um produto")
    @PatchMapping("/{id}/reativar")
    public ProdutoResponse reativar(@PathVariable Long id) {
        return ProdutoResponse.de(produtos.reativar(id));
    }

    @Operation(summary = "Lista a grade (variações) de um produto")
    @GetMapping("/{id}/variacoes")
    public List<VariacaoResponse> listarVariacoes(@PathVariable Long id) {
        return variacoes.listarPorProduto(id).stream().map(VariacaoResponse::de).toList();
    }

    @Operation(summary = "Adiciona uma variação (tamanho + cor) ao produto; o SKU é gerado automaticamente")
    @PostMapping("/{id}/variacoes")
    public ResponseEntity<VariacaoResponse> adicionarVariacao(@PathVariable Long id,
                                                              @Valid @RequestBody VariacaoRequest requisicao) {
        Variacao criada = variacoes.adicionar(id, requisicao.paraComando());
        URI local = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/variacoes/{id}").buildAndExpand(criada.getId()).toUri();
        return ResponseEntity.created(local).body(VariacaoResponse.de(criada));
    }
}
