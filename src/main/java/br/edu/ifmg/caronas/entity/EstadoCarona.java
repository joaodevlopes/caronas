package br.edu.ifmg.caronas.entity;

/**
 * Os 5 estados da carona. É o valor salvo no banco (coluna {@code estado}).
 *
 * <p>Cada valor aponta para o objeto do padrão State com as regras daquele estado. A {@link Carona} pede a
 * ação para {@link #regras()}, e o estado decide se aceita e para qual estado a carona vai.
 */
public enum EstadoCarona {
    ABERTA("aberta", new EstadoAberta()),
    LOTADA("lotada", new EstadoLotada()),
    EM_ANDAMENTO("em andamento", new EstadoEmAndamento()),
    CONCLUIDA("concluída", new EstadoConcluida()),
    CANCELADA("cancelada", new EstadoCancelada());

    private final String descricao;
    private final EstadoDaCarona comportamento;

    EstadoCarona(String descricao, EstadoDaCarona comportamento) {
        this.descricao = descricao;
        this.comportamento = comportamento;
    }

    /**
     * Nome do estado para mostrar em mensagens, como "A carona está lotada."
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Objeto do padrão State com o que é permitido neste estado.
     */
    public EstadoDaCarona regras() {
        return comportamento;
    }
}
