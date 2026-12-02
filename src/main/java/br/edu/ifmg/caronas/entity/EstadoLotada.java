package br.edu.ifmg.caronas.entity;

/**
 * Carona lotada: não aceita pedidos. Se um passageiro desiste, a vaga volta e a carona reabre.
 */
final class EstadoLotada extends EstadoDaCarona {

    /**
     * Libera uma vaga e a carona volta para ABERTA.
     */
    @Override
    void liberarVaga(Carona carona) {
        carona.liberarUmaVaga();
        carona.mudarPara(EstadoCarona.ABERTA);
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
