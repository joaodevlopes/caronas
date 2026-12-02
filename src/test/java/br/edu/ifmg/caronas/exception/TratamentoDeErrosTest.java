package br.edu.ifmg.caronas.exception;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Confere a mensagem do conflito de gravação (trava otimista).
 */
class TratamentoDeErrosTest {

    @Test
    void conflitoExplicaQueAlguemMudouACaronaAoMesmoTempo() {
        String mensagem = new TratamentoDeErros().alteradaAoMesmoTempo().mensagem();

        assertTrue(mensagem.contains("ao mesmo tempo"));
    }
}
