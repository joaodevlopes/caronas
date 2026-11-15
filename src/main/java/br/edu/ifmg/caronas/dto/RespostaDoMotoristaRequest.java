package br.edu.ifmg.caronas.dto;

/**
 * JSON que chega quando o motorista aprova ou recusa um pedido. Identifica quem está respondendo.
 */
public record RespostaDoMotoristaRequest(String motoristaId) {
}
