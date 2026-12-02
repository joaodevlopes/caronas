package br.edu.ifmg.caronas.entity;

/**
 * Carona cancelada: estado final, nenhuma ação é permitida.
 *
 * <p>Não sobrescreve nada. Todas as ações caem na versão de {@link EstadoDaCarona}, que recusa.
 */
final class EstadoCancelada extends EstadoDaCarona {
}
