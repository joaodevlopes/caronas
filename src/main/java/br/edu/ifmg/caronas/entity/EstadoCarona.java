package br.edu.ifmg.caronas.entity;

/**
 * Estados da carona.
 *
 * <p>Versão inicial com enum. A tarefa "Implementar os estados da carona" troca isto pelo padrão State,
 * com uma classe por estado dizendo o que é permitido nele.
 */
public enum EstadoCarona {
    ABERTA("aberta"),
    LOTADA("lotada"),
    EM_ANDAMENTO("em andamento"),
    CONCLUIDA("concluída"),
    CANCELADA("cancelada");

    private final String descricao;

    EstadoCarona(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Nome do estado para mostrar em mensagens, como "A carona está lotada."
     */
    public String getDescricao() {
        return descricao;
    }
}
