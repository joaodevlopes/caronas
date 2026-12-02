package br.edu.ifmg.caronas.entity;

import br.edu.ifmg.caronas.exception.RegraVioladaException;

/**
 * Padrão State: o que a carona pode fazer depende do estado em que ela está.
 *
 * <p>Cada estado é uma subclasse e sobrescreve só as ações que ele permite. Uma ação que o estado não
 * sobrescreve cai na versão desta classe, que recusa com uma mensagem. Assim a {@link Carona} não precisa
 * de {@code if (estado == ...)} em cada método, e um estado novo é só uma classe nova.
 *
 * <p>Os métodos de ação são de pacote: só a {@link Carona} chama, nunca o service ou o controller.
 */
@SuppressWarnings("PMD.AbstractClassWithoutAbstractMethod") // Abstrata para não ser usada sem um estado concreto;
// os métodos têm corpo porque o comportamento padrão de toda ação é recusar.
public abstract class EstadoDaCarona {

    /**
     * Diz se passageiros podem pedir vaga neste estado.
     */
    public boolean aceitaPedidos() {
        return false;
    }

    /**
     * Diz se os participantes podem se avaliar neste estado.
     */
    public boolean aceitaAvaliacoes() {
        return false;
    }

    void ocuparVaga(Carona carona) {
        throw new RegraVioladaException("A carona está " + carona.getEstado().getDescricao() + ".");
    }

    void liberarVaga(Carona carona) {
        throw naoPode("liberar a vaga", carona);
    }

    void cancelar(Carona carona) {
        throw naoPode("cancelar a carona", carona);
    }

    void iniciar(Carona carona) {
        throw naoPode("iniciar a viagem", carona);
    }

    void concluir(Carona carona) {
        throw naoPode("concluir a viagem", carona);
    }

    private RegraVioladaException naoPode(String acao, Carona carona) {
        return new RegraVioladaException(
                "Não é possível " + acao + ": a carona está " + carona.getEstado().getDescricao() + ".");
    }
}
