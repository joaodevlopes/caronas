package br.edu.ifmg.caronas.dominio;

/**
 * Estados da carona.
 *
 * <p>Versão inicial com enum. A tarefa "Implementar os estados da carona" troca isto pelo padrão State,
 * com uma classe por estado dizendo o que é permitido nele.
 */
public enum EstadoCarona {
    ABERTA,
    LOTADA,
    EM_ANDAMENTO,
    CONCLUIDA,
    CANCELADA
}
