package br.edu.ifmg.caronas.service;

import br.edu.ifmg.caronas.entity.Avaliacao;
import java.util.List;

/**
 * Como uma pessoa foi avaliada: média das notas (0 se ninguém avaliou ainda) e as avaliações.
 */
public record Reputacao(String usuarioId, double media, List<Avaliacao> avaliacoes) {
}
