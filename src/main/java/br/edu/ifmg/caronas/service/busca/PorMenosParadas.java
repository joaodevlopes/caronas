package br.edu.ifmg.caronas.service.busca;

import br.edu.ifmg.caronas.entity.Carona;
import java.util.Comparator;
import org.springframework.stereotype.Component;

/**
 * A carona com menos paradas aparece primeiro, porque tende a ser a viagem mais direta.
 * Empate: a que sai mais cedo.
 */
@Component
public class PorMenosParadas implements CriterioDeOrdenacao {

    @Override
    public String nome() {
        return "paradas";
    }

    @Override
    public Comparator<Carona> comparador() {
        return Comparator.comparingInt((Carona carona) -> carona.getParadas().size())
                .thenComparing(Carona::getSaida);
    }
}
