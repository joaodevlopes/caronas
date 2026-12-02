package br.edu.ifmg.caronas.entity;

/**
 * Viagem em andamento: ninguém entra nem sai. A única ação possível é concluir.
 */
final class EstadoEmAndamento extends EstadoDaCarona {

    @Override
    void concluir(Carona carona) {
        carona.mudarPara(EstadoCarona.CONCLUIDA);
    }
}
