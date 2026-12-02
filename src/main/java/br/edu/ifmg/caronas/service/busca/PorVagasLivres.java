package br.edu.ifmg.caronas.service.busca;

import br.edu.ifmg.caronas.entity.Carona;
import java.util.Comparator;
import org.springframework.stereotype.Component;

/**
 * A carona com mais vagas livres aparece primeiro. Empate: a que sai mais cedo.
 * Serve para quem viaja em grupo.
 */
@Component
public class PorVagasLivres implements CriterioDeOrdenacao {

    @Override
    public String nome() {
        return "vagas";
    }

    @Override
    public Comparator<Carona> comparador() {
        return Comparator.comparingInt(Carona::vagasLivres).reversed()
                .thenComparing(Carona::getSaida);
    }
}
