package br.edu.ifmg.caronas.entity;

/**
 * Carona aberta: aceita pedidos, ocupa e libera vagas, pode ser cancelada ou começar.
 */
final class EstadoAberta extends EstadoDaCarona {

    @Override
    public boolean aceitaPedidos() {
        return true;
    }

    /**
     * Ocupa uma vaga. Se era a última, a carona passa para LOTADA.
     */
    @Override
    void ocuparVaga(Carona carona) {
        carona.ocuparUmaVaga();
        if (carona.vagasCheias()) {
            carona.mudarPara(EstadoCarona.LOTADA);
        }
    }

    @Override
    void liberarVaga(Carona carona) {
        carona.liberarUmaVaga();
    }

    @Override
    void cancelar(Carona carona) {
        carona.mudarPara(EstadoCarona.CANCELADA);
    }

    @Override
    void iniciar(Carona carona) {
        carona.mudarPara(EstadoCarona.EM_ANDAMENTO);
    }
}
