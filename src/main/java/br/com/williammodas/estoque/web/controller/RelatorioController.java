package br.com.williammodas.estoque.web.controller;

import br.com.williammodas.estoque.application.consulta.Consultas.ItemEstoqueBaixo;
import br.com.williammodas.estoque.application.consulta.Consultas.RelatorioProdutosParados;
import br.com.williammodas.estoque.application.consulta.Consultas.ValorEmEstoque;
import br.com.williammodas.estoque.application.service.RelatorioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Relatórios")
@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    @Operation(summary = "Variações com saldo ≤ mínimo e sugestão de quantas peças repor")
    @GetMapping("/estoque-baixo")
    public List<ItemEstoqueBaixo> estoqueBaixo() {
        return service.estoqueBaixo();
    }

    @Operation(summary = "Valor do estoque a preço de custo e de venda, total e por categoria")
    @GetMapping("/valor-estoque")
    public ValorEmEstoque valorEmEstoque() {
        return service.valorEmEstoque();
    }

    @Operation(summary = "Variações com saldo e sem nenhuma venda nos últimos N dias")
    @GetMapping("/produtos-parados")
    public RelatorioProdutosParados produtosParados(@RequestParam(defaultValue = "30") int dias) {
        return service.produtosParados(dias);
    }
}
