package br.edu.ifmg.caronas.service.busca;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.repository.AvaliacaoRepository;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * O motorista com a maior média de avaliações aparece primeiro. Motorista sem avaliação vai para o fim.
 * Empate: a que sai mais cedo.
 *
 * <p>Este critério entrou depois da busca pronta e não mudou nenhuma linha do {@code BuscaService}:
 * é o padrão Strategy permitindo extensão sem modificação.
 */
@Component
public class PorMelhorAvaliado implements CriterioDeOrdenacao {

    private final AvaliacaoRepository avaliacoes;

    public PorMelhorAvaliado(AvaliacaoRepository avaliacoes) {
        this.avaliacoes = avaliacoes;
    }

    @Override
    public String nome() {
        return "avaliacao";
    }

    /**
     * Guarda a média de cada motorista para não consultar o banco a cada comparação.
     */
    @Override
    public Comparator<Carona> comparador() {
        Map<String, Double> medias = new HashMap<>();
        Comparator<Carona> pelaMedia = Comparator.comparingDouble((Carona carona) ->
                medias.computeIfAbsent(carona.getMotoristaId(), this::mediaOuMenosUm));
        return pelaMedia.reversed().thenComparing(Carona::getSaida);
    }

    private double mediaOuMenosUm(String motoristaId) {
        Double media = avaliacoes.mediaDoAvaliado(motoristaId);
        return media == null ? -1 : media;
    }
}
