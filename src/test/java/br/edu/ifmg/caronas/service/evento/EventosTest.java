package br.edu.ifmg.caronas.service.evento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifmg.caronas.entity.Aviso;
import br.edu.ifmg.caronas.externo.EmailAdapter;
import br.edu.ifmg.caronas.externo.ServicoDeEmailSimulado;
import br.edu.ifmg.caronas.repository.AvisoRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Testa o padrão Observer (publicador e ouvintes) e o padrão Adapter (e-mail).
 */
class EventosTest {

    private static final EventoDaCarona APROVADO =
            new EventoDaCarona(TipoDeEvento.PEDIDO_APROVADO, "bruno", "c1", "Seu pedido foi aprovado.");

    // ---------- Observer ----------

    @Test
    void publicadorAvisaTodosOsOuvintes() {
        OuvinteDeEventos primeiro = mock(OuvinteDeEventos.class);
        OuvinteDeEventos segundo = mock(OuvinteDeEventos.class);

        new PublicadorDeEventos(List.of(primeiro, segundo)).publicar(APROVADO);

        verify(primeiro).quandoAcontecer(APROVADO);
        verify(segundo).quandoAcontecer(APROVADO);
    }

    @Test
    void ouvinteQueFalhaNaoImpedeOsOutros() {
        OuvinteDeEventos quebrado = mock(OuvinteDeEventos.class);
        OuvinteDeEventos bom = mock(OuvinteDeEventos.class);
        doThrow(new IllegalStateException("e-mail fora do ar")).when(quebrado).quandoAcontecer(any());

        new PublicadorDeEventos(List.of(quebrado, bom)).publicar(APROVADO);

        verify(bom).quandoAcontecer(APROVADO);
    }

    @Test
    void caixaDeAvisosGuardaOAvisoComAHoraDoRelogio() {
        AvisoRepository avisos = mock(AvisoRepository.class);
        Clock relogio = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);

        new CaixaDeAvisos(avisos, relogio).quandoAcontecer(APROVADO);

        ArgumentCaptor<Aviso> salvo = ArgumentCaptor.forClass(Aviso.class);
        verify(avisos).save(salvo.capture());
        assertEquals("bruno", salvo.getValue().getDestinatarioId());
        assertEquals("Pedido aprovado", salvo.getValue().getTitulo());
        assertEquals("Seu pedido foi aprovado.", salvo.getValue().getMensagem());
        assertEquals(LocalDateTime.of(2026, 12, 1, 10, 0), salvo.getValue().getCriadoEm());
    }

    @Test
    void avisoPorEmailUsaONotificador() {
        Notificador notificador = mock(Notificador.class);

        new AvisoPorEmail(notificador).quandoAcontecer(APROVADO);

        verify(notificador).enviar("bruno", "Pedido aprovado", "Seu pedido foi aprovado.");
    }

    // ---------- Adapter ----------

    @Test
    void adaptadorTraduzParaOFormatoDoServicoDeEmail() {
        ServicoDeEmailSimulado servico = mock(ServicoDeEmailSimulado.class);
        when(servico.enviarEmail(anyString(), anyString(), anyString())).thenReturn(ServicoDeEmailSimulado.ENVIADO);

        new EmailAdapter(servico).enviar("bruno", "Pedido aprovado", "Vaga <confirmada>");

        verify(servico).enviarEmail(eq("bruno@caronas.ifmg.edu.br"), eq("[Caronas] Pedido aprovado"),
                contains("Vaga &lt;confirmada&gt;"));
    }

    @Test
    void adaptadorTransformaCodigoDeErroEmExcecao() {
        ServicoDeEmailSimulado servico = mock(ServicoDeEmailSimulado.class);
        when(servico.enviarEmail(anyString(), anyString(), anyString()))
                .thenReturn(ServicoDeEmailSimulado.ENDERECO_INVALIDO);

        assertThrows(IllegalStateException.class,
                () -> new EmailAdapter(servico).enviar("bruno", "Pedido aprovado", "texto"));
    }

    @Test
    void servicoSimuladoRecusaEnderecoSemArroba() {
        ServicoDeEmailSimulado servico = new ServicoDeEmailSimulado();

        assertEquals(ServicoDeEmailSimulado.ENVIADO, servico.enviarEmail("a@b.com", "assunto", "corpo"));
        assertEquals(ServicoDeEmailSimulado.ENDERECO_INVALIDO, servico.enviarEmail("sem-arroba", "assunto", "c"));
    }
}
