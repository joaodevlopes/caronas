package br.edu.ifmg.caronas.entity;

/**
 * Situação do pedido de vaga feito por um passageiro. CANCELADA: o passageiro desistiu ou a carona foi cancelada.
 */
public enum StatusSolicitacao {
    PENDENTE,
    APROVADA,
    RECUSADA,
    CANCELADA
}
