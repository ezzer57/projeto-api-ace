package br.com.williammodas.estoque.web;

import br.com.williammodas.estoque.application.service.MovimentacaoService;
import br.com.williammodas.estoque.domain.exception.EstoqueInsuficienteException;
import br.com.williammodas.estoque.domain.model.Movimentacao;
import br.com.williammodas.estoque.domain.model.TipoMovimentacao;
import br.com.williammodas.estoque.web.controller.MovimentacaoController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Testa a camada web isolada: rota, validação e tradução de erros para HTTP. */
@WebMvcTest(MovimentacaoController.class)
class MovimentacaoControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    MovimentacaoService service;

    @Test
    void registraVendaERetorna201() throws Exception {
        when(service.registrar(any())).thenReturn(new Movimentacao(1L, 7L, TipoMovimentacao.SAIDA_VENDA, 2, 10, 8,
                null, "Ana", LocalDateTime.of(2026, 11, 25, 10, 0)));

        mvc.perform(post("/api/movimentacoes").contentType(MediaType.APPLICATION_JSON).content("""
                        {"variacaoId": 7, "tipo": "SAIDA_VENDA", "quantidade": 2, "responsavel": "Ana"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoPosterior").value(8))
                .andExpect(jsonPath("$.descricaoTipo").value("Saída por venda"));
    }

    @Test
    void corpoSemCamposObrigatoriosRetorna400() throws Exception {
        mvc.perform(post("/api/movimentacoes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.variacaoId").exists())
                .andExpect(jsonPath("$.campos.tipo").exists());
    }

    @Test
    void tipoInexistenteRetorna400() throws Exception {
        mvc.perform(post("/api/movimentacoes").contentType(MediaType.APPLICATION_JSON).content("""
                        {"variacaoId": 7, "tipo": "ROUBO", "quantidade": 1}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void estoqueInsuficienteRetorna422() throws Exception {
        when(service.registrar(any())).thenThrow(new EstoqueInsuficienteException("WM1-P-AZUL", 1, 3));

        mvc.perform(post("/api/movimentacoes").contentType(MediaType.APPLICATION_JSON).content("""
                        {"variacaoId": 1, "tipo": "SAIDA_VENDA", "quantidade": 3}
                        """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Regra de negócio violada"));
    }
}
