package br.edu.ifmg.caronas.entity;

/**
 * Viagem concluída: estado final. A única coisa permitida é avaliar os participantes.
 */
final class EstadoConcluida extends EstadoDaCarona {

    @Override
    public boolean aceitaAvaliacoes() {
        return true;
    }
}
