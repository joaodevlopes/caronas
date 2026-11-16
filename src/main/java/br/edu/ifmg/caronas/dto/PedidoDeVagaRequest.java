package br.edu.ifmg.caronas.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * JSON que chega quando um passageiro pede vaga.
 */
public record PedidoDeVagaRequest(@Schema(example = "bruno") String passageiroId) {
}
