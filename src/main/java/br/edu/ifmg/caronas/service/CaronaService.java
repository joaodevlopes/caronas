package br.edu.ifmg.caronas.service;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.exception.NaoEncontradoException;
import br.edu.ifmg.caronas.repository.CaronaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ações sobre caronas: publicar, buscar uma e listar todas.
 *
 * <p>Versão inicial de publicar: só cria e salva. A tarefa "Implementar publicar carona" acrescenta
 * as regras de horário no futuro e origem diferente do destino, cada uma com teste.
 */
@Service
public class CaronaService {

    private final CaronaRepository caronas;

    public CaronaService(CaronaRepository caronas) {
        this.caronas = caronas;
    }

    @Transactional
    public Carona publicar(String motoristaId, List<String> paradas, LocalDateTime saida, int vagas) {
        Carona carona = new Carona(motoristaId, paradas, saida, vagas);
        caronas.save(carona);
        return carona;
    }

    @Transactional(readOnly = true)
    public Carona buscarPorId(String id) {
        return caronas.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Carona não encontrada."));
    }

    @Transactional(readOnly = true)
    public List<Carona> listarTodas() {
        return caronas.findAll();
    }
}
