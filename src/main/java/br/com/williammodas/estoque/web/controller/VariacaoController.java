package br.com.williammodas.estoque.web.controller;

import br.com.williammodas.estoque.application.service.MovimentacaoService;
import br.com.williammodas.estoque.application.service.VariacaoService;
import br.com.williammodas.estoque.web.dto.Requisicoes.EstoqueMinimoRequest;
import br.com.williammodas.estoque.web.dto.Respostas.MovimentacaoResponse;
import br.com.williammodas.estoque.web.dto.Respostas.VariacaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Variações (grade)")
@RestController
@RequestMapping("/api/variacoes")
public class VariacaoController {

    private final VariacaoService variacoes;
    private final MovimentacaoService movimentacoes;

    public VariacaoController(VariacaoService variacoes, MovimentacaoService movimentacoes) {
        this.variacoes = variacoes;
        this.movimentacoes = movimentacoes;
    }

    @Operation(summary = "Consulta uma variação e seu saldo")
    @GetMapping("/{id}")
    public VariacaoResponse buscar(@PathVariable Long id) {
        return VariacaoResponse.de(variacoes.buscar(id));
    }

    @Operation(summary = "Consulta uma variação pelo SKU (ex.: etiqueta da peça)")
    @GetMapping("/sku/{sku}")
    public VariacaoResponse buscarPorSku(@PathVariable String sku) {
        return VariacaoResponse.de(variacoes.buscarPorSku(sku));
    }

    @Operation(summary = "Altera o estoque mínimo da variação")
    @PatchMapping("/{id}/estoque-minimo")
    public VariacaoResponse definirEstoqueMinimo(@PathVariable Long id,
                                                 @Valid @RequestBody EstoqueMinimoRequest requisicao) {
        return VariacaoResponse.de(variacoes.definirEstoqueMinimo(id, requisicao.estoqueMinimo()));
    }

    @Operation(summary = "Histórico de movimentações da variação (mais recentes primeiro)")
    @GetMapping("/{id}/movimentacoes")
    public List<MovimentacaoResponse> historico(@PathVariable Long id) {
        return movimentacoes.historicoDaVariacao(id).stream().map(MovimentacaoResponse::de).toList();
    }
}
