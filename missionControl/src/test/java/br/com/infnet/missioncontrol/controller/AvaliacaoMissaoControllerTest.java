package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AvaliacaoMissaoController.class)
@DisplayName("Exercício: 2 - Endpoint de avaliação de missão")
class AvaliacaoMissaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    @DisplayName("deve retornar missão pronta para lançamento")
    void deveRetornarMissaoPronta() throws Exception {
        when(avaliacaoMissaoService.avaliar(1L))
                .thenReturn(new AvaliacaoMissaoResponse(1L, true, "Missão pronta para lançamento"));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(1))
                .andExpect(jsonPath("$.prontaParaLancamento").value(true))
                .andExpect(jsonPath("$.mensagem").value("Missão pronta para lançamento"));

        verify(avaliacaoMissaoService).avaliar(1L);
    }

    @Test
    @DisplayName("deve retornar missão não pronta para lançamento")
    void deveRetornarMissaoNaoPronta() throws Exception {
        when(avaliacaoMissaoService.avaliar(2L))
                .thenReturn(new AvaliacaoMissaoResponse(2L, false, "A missão precisa estar planejada"));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(2))
                .andExpect(jsonPath("$.prontaParaLancamento").value(false))
                .andExpect(jsonPath("$.mensagem").value("A missão precisa estar planejada"));

        verify(avaliacaoMissaoService).avaliar(2L);
    }

    @Test
    @DisplayName("deve retornar erro para ID inválido")
    void deveRetornarErroParaIdInvalido() throws Exception {
        when(avaliacaoMissaoService.avaliar(-1L))
                .thenThrow(new IllegalArgumentException("O ID da missão deve ser positivo"));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", -1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O ID da missão deve ser positivo"));

        verify(avaliacaoMissaoService).avaliar(-1L);
    }

    @Test
    @DisplayName("deve retornar erro para missão inexistente")
    void deveRetornarErroParaMissaoInexistente() throws Exception {
        when(avaliacaoMissaoService.avaliar(99L))
                .thenThrow(new NoSuchElementException("Missão não encontrada"));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Missão não encontrada"));

        verify(avaliacaoMissaoService).avaliar(99L);
    }
}
