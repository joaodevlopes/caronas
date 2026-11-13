package br.edu.ifmg.caronas.aplicacao;

import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.CaronaRepository;
import br.edu.ifmg.caronas.dominio.Rota;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Motorista publica uma carona.
 *
 * <p>Versão inicial, só cria e salva. A tarefa "Implementar publicar carona" acrescenta as regras:
 * horário no futuro, pelo menos 1 vaga e origem diferente do destino, cada uma com teste.
 */
public class PublicarCarona {

    private final CaronaRepository caronas;

    public PublicarCarona(CaronaRepository caronas) {
        this.caronas = caronas;
    }

    public Carona executar(String motoristaId, List<String> paradas, LocalDateTime saida, int vagas) {
        Carona carona = Carona.nova(UUID.randomUUID().toString(), motoristaId, new Rota(paradas), saida, vagas);
        caronas.salvar(carona);
        return carona;
    }
}
