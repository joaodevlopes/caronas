package br.edu.ifmg.caronas.entity;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Pedido de vaga de um passageiro em uma carona. O motorista aprova ou recusa.
 */
@Entity
public class Solicitacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(optional = false)
    private Carona carona;

    @Column(nullable = false)
    private String passageiroId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacao status;

    /**
     * Construtor vazio exigido pelo JPA para ler a solicitação do banco.
     */
    protected Solicitacao() {
    }

    /**
     * Cria um pedido pendente.
     */
    public Solicitacao(Carona carona, String passageiroId) {
        if (passageiroId == null || passageiroId.isBlank()) {
            throw new RegraVioladaException("A solicitação precisa de um passageiro.");
        }
        this.carona = carona;
        this.passageiroId = passageiroId;
        this.status = StatusSolicitacao.PENDENTE;
    }

    public void aprovar() {
        exigirPendente();
        status = StatusSolicitacao.APROVADA;
    }

    public void recusar() {
        exigirPendente();
        status = StatusSolicitacao.RECUSADA;
    }

    /**
     * Encerra o pedido: o passageiro desistiu ou a carona foi cancelada.
     * Quem chama devolve a vaga à carona se o pedido estava aprovado.
     */
    public void cancelar() {
        if (!ativa()) {
            throw new RegraVioladaException("Esta solicitação já foi encerrada.");
        }
        status = StatusSolicitacao.CANCELADA;
    }

    /**
     * Pendente ou aprovada. Uma solicitação ativa impede o mesmo passageiro de pedir de novo na mesma carona.
     */
    public boolean ativa() {
        return status == StatusSolicitacao.PENDENTE || status == StatusSolicitacao.APROVADA;
    }

    public boolean aprovada() {
        return status == StatusSolicitacao.APROVADA;
    }

    public boolean ehDoPassageiro(String usuarioId) {
        return passageiroId.equals(usuarioId);
    }

    private void exigirPendente() {
        if (status != StatusSolicitacao.PENDENTE) {
            throw new RegraVioladaException("Esta solicitação já foi respondida.");
        }
    }

    public String getId() {
        return id;
    }

    public Carona getCarona() {
        return carona;
    }

    public String getPassageiroId() {
        return passageiroId;
    }

    public StatusSolicitacao getStatus() {
        return status;
    }
}
