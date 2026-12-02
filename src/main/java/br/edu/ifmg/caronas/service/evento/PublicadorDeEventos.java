package br.edu.ifmg.caronas.service.evento;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Padrão Observer: o sujeito. Os services avisam que algo aconteceu, e ele repassa a todos os ouvintes.
 *
 * <p>O Spring entrega a lista com todas as classes que implementam {@link OuvinteDeEventos}.
 * Assim o service não sabe quem recebe o aviso nem como.
 *
 * <p>Se um ouvinte falha (por exemplo, o e-mail fora do ar), o erro fica no log e os outros ouvintes
 * continuam. Um aviso que não chegou não pode desfazer a aprovação de uma vaga.
 */
@Component
public class PublicadorDeEventos {

    private static final Logger LOG = LoggerFactory.getLogger(PublicadorDeEventos.class);

    private final List<OuvinteDeEventos> ouvintes;

    public PublicadorDeEventos(List<OuvinteDeEventos> ouvintes) {
        this.ouvintes = List.copyOf(ouvintes);
    }

    @SuppressWarnings("PMD.AvoidCatchingGenericException") // De propósito: qualquer falha de um ouvinte
    // fica isolada nele. Ver o comentário da classe.
    public void publicar(EventoDaCarona evento) {
        for (OuvinteDeEventos ouvinte : ouvintes) {
            try {
                ouvinte.quandoAcontecer(evento);
            } catch (RuntimeException erro) {
                LOG.warn("O aviso {} para {} falhou em {}: {}", evento.tipo(), evento.destinatarioId(),
                        ouvinte.getClass().getSimpleName(), erro.getMessage());
            }
        }
    }
}
