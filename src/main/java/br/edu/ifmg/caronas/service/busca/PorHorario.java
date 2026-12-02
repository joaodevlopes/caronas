package br.edu.ifmg.caronas.service.busca;

import br.edu.ifmg.caronas.entity.Carona;
import java.util.Comparator;
import org.springframework.stereotype.Component;

/**
 * Critério padrão: a carona que sai mais cedo aparece primeiro.
 */
@Component
public class PorHorario implements CriterioDeOrdenacao {

    @Override
    public String nome() {
        return "horario";
    }

    @Override
    public Comparator<Carona> comparador() {
        return Comparator.comparing(Carona::getSaida);
    }
}
