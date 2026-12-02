package br.edu.ifmg.caronas.service.evento;

import br.edu.ifmg.caronas.entity.Aviso;
import br.edu.ifmg.caronas.repository.AvisoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/**
 * Ouvinte que guarda cada evento como aviso no banco. O usuário vê os avisos em
 * {@code GET /usuarios/{id}/avisos}.
 */
@Component
public class CaixaDeAvisos implements OuvinteDeEventos {

    private final AvisoRepository avisos;
    private final Clock relogio;

    public CaixaDeAvisos(AvisoRepository avisos, Clock relogio) {
        this.avisos = avisos;
        this.relogio = relogio;
    }

    @Override
    public void quandoAcontecer(EventoDaCarona evento) {
        avisos.save(new Aviso(evento.destinatarioId(), evento.caronaId(), evento.tipo().getTitulo(),
                evento.mensagem(), LocalDateTime.now(relogio)));
    }
}
