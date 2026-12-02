package br.edu.ifmg.caronas.service.evento;

import org.springframework.stereotype.Component;

/**
 * Ouvinte que manda cada evento por e-mail, usando um {@link Notificador}.
 *
 * <p>Não sabe qual serviço de e-mail existe por trás: isso fica no adaptador.
 */
@Component
public class AvisoPorEmail implements OuvinteDeEventos {

    private final Notificador notificador;

    public AvisoPorEmail(Notificador notificador) {
        this.notificador = notificador;
    }

    @Override
    public void quandoAcontecer(EventoDaCarona evento) {
        notificador.enviar(evento.destinatarioId(), evento.tipo().getTitulo(), evento.mensagem());
    }
}
