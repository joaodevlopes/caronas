package br.edu.ifmg.caronas.entity;

/**
 * Estado final, usado por CONCLUIDA e CANCELADA: nenhuma ação é permitida.
 *
 * <p>Não sobrescreve nada. Todas as ações caem na versão de {@link EstadoDaCarona}, que recusa.
 */
final class EstadoEncerrada extends EstadoDaCarona {
}
