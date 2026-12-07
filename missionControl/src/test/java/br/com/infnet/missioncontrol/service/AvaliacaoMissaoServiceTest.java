package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Exercício: 1 - Avaliação de missão no service")
class AvaliacaoMissaoServiceTest {

    @Mock
    private MissaoService missaoService;

    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    @DisplayName("deve aprovar missão planejada com tripulante e lançamento neste ano")
    void deveAprovarMissaoComLancamentoNesteAno() {
        Missao missao = criarMissao(StatusMissao.PLANEJADA, List.of("Ana"), Year.now().getValue());
        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(1L);

        assertTrue(resultado.prontaParaLancamento());
        assertEquals(1L, resultado.missaoId());
        assertEquals("Missão pronta para lançamento", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("deve aprovar missão com lançamento no próximo ano")
    void deveAprovarMissaoComLancamentoNoProximoAno() {
        Missao missao = criarMissao(StatusMissao.PLANEJADA, List.of("Ana"), Year.now().getValue() + 1);
        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(1L);

        assertTrue(resultado.prontaParaLancamento());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("deve rejeitar missão em andamento")
    void deveRejeitarMissaoEmAndamento() {
        Missao missao = criarMissao(StatusMissao.EM_ANDAMENTO, List.of("Ana"), Year.now().getValue());
        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(1L);

        assertFalse(resultado.prontaParaLancamento());
        assertEquals("A missão precisa estar planejada", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("deve rejeitar missão sem tripulantes")
    void deveRejeitarMissaoSemTripulantes() {
        Missao missao = criarMissao(StatusMissao.PLANEJADA, List.of(), Year.now().getValue());
        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(1L);

        assertFalse(resultado.prontaParaLancamento());
        assertEquals("A missão precisa ter ao menos um tripulante", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("deve rejeitar lançamento no passado")
    void deveRejeitarLancamentoNoPassado() {
        Missao missao = criarMissao(StatusMissao.PLANEJADA, List.of("Ana"), Year.now().getValue() - 1);
        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(1L);

        assertFalse(resultado.prontaParaLancamento());
        assertEquals("O ano de lançamento não pode estar no passado", resultado.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("deve rejeitar missão inexistente")
    void deveRejeitarMissaoInexistente() {
        when(missaoService.buscarPeloId(99L)).thenReturn(null);

        NoSuchElementException excecao = assertThrows(
                NoSuchElementException.class, () -> avaliacaoMissaoService.avaliar(99L));

        assertEquals("Missão não encontrada", excecao.getMessage());
        verify(missaoService, times(1)).buscarPeloId(99L);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    @DisplayName("deve rejeitar ID inválido")
    void deveRejeitarIdInvalido(Long id) {
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class, () -> avaliacaoMissaoService.avaliar(id));

        assertEquals("O ID da missão deve ser positivo", excecao.getMessage());
        verifyNoInteractions(missaoService);
    }

    private Missao criarMissao(StatusMissao status, List<String> tripulantes, Integer anoLancamento) {
        Missao missao = new Missao();
        missao.setId(1L);
        missao.setStatus(status);
        missao.setTripulantes(tripulantes);
        missao.setAnoLancamento(anoLancamento);
        return missao;
    }
}
