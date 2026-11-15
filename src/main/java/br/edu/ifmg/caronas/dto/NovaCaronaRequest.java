package br.edu.ifmg.caronas.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * JSON que chega para publicar uma carona.
 */
public record NovaCaronaRequest(String motoristaId, List<String> paradas, LocalDateTime saida, int vagas) {
}
