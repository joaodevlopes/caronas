package br.edu.ifmg.caronas.dto;

/**
 * JSON que chega quando um passageiro pede vaga.
 */
public record PedidoDeVagaRequest(String passageiroId) {
}
