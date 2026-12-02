package br.edu.ifmg.caronas.service;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.EstadoCarona;
import br.edu.ifmg.caronas.exception.RegraVioladaException;
import br.edu.ifmg.caronas.repository.CaronaRepository;
import br.edu.ifmg.caronas.service.busca.CriterioDeOrdenacao;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Busca de caronas para um passageiro: acha as caronas abertas que passam pela origem e depois pelo destino
 * dele, e ordena pelo critério escolhido (padrão Strategy).
 */
@Service
public class BuscaService {

    /** Critério usado quando o passageiro não escolhe nenhum. */
    public static final String CRITERIO_PADRAO = "horario";

    private final CaronaRepository caronas;
    private final Map<String, CriterioDeOrdenacao> criterios = new TreeMap<>();

    /**
     * O Spring entrega todos os critérios que existem (cada classe com {@code @Component}).
     */
    public BuscaService(CaronaRepository caronas, List<CriterioDeOrdenacao> criterios) {
        this.caronas = caronas;
        for (CriterioDeOrdenacao criterio : criterios) {
            this.criterios.put(criterio.nome(), criterio);
        }
    }

    @Transactional(readOnly = true)
    public List<Carona> buscar(String origem, String destino, String ordenarPor) {
        if (origem == null || origem.isBlank() || destino == null || destino.isBlank()) {
            throw new RegraVioladaException("Informe a origem e o destino.");
        }
        CriterioDeOrdenacao criterio = escolher(ordenarPor);
        return caronas.findByEstado(EstadoCarona.ABERTA).stream()
                .filter(carona -> carona.servePara(origem, destino))
                .sorted(criterio.comparador())
                .toList();
    }

    /**
     * Nomes aceitos no parâmetro {@code ordenarPor}, em ordem alfabética.
     */
    public Set<String> criteriosDisponiveis() {
        return criterios.keySet();
    }

    private CriterioDeOrdenacao escolher(String ordenarPor) {
        String nome = (ordenarPor == null || ordenarPor.isBlank()) ? CRITERIO_PADRAO : ordenarPor.trim();
        CriterioDeOrdenacao criterio = criterios.get(nome);
        if (criterio == null) {
            throw new RegraVioladaException("Critério de ordenação desconhecido: " + nome
                    + ". Use um destes: " + String.join(", ", criterios.keySet()) + ".");
        }
        return criterio;
    }
}
