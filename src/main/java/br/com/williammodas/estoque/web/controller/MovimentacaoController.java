package br.com.williammodas.estoque.web.controller;

import br.com.williammodas.estoque.application.service.MovimentacaoService;
import br.com.williammodas.estoque.domain.model.Movimentacao;
import br.com.williammodas.estoque.web.dto.Requisicoes.MovimentacaoRequest;
import br.com.williammodas.estoque.web.dto.Respostas.MovimentacaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Movimentações")
@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService service;

    public MovimentacaoController(MovimentacaoService service) {
        this.service = service;
    }

    @Operation(summary = "Registra entrada, venda, devolução, perda ou ajuste de inventário",
            description = "Atualiza o saldo da variação e grava o histórico. Se o saldo ficar ≤ mínimo, "
                    + "é disparado o alerta de estoque baixo.")
    @PostMapping
    public ResponseEntity<MovimentacaoResponse> registrar(@Valid @RequestBody MovimentacaoRequest requisicao) {
        Movimentacao registrada = service.registrar(requisicao.paraComando());
        return ResponseEntity.status(201).body(MovimentacaoResponse.de(registrada));
    }

    @Operation(summary = "Lista movimentações de um período (datas inclusivas, formato AAAA-MM-DD)")
    @GetMapping
    public List<MovimentacaoResponse> listarPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return service.listarPorPeriodo(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay().minusNanos(1000))
                .stream().map(MovimentacaoResponse::de).toList();
    }
}
