package br.edu.ifmg.caronas.dominio;

/**
 * Pedido de vaga de um passageiro em uma carona. O motorista aprova ou recusa.
 */
public class Solicitacao {

    private final String id;
    private final String caronaId;
    private final String passageiroId;
    private StatusSolicitacao status;

    private Solicitacao(String id, String caronaId, String passageiroId, StatusSolicitacao status) {
        if (passageiroId == null || passageiroId.isBlank()) {
            throw new RegraVioladaException("A solicitação precisa de um passageiro.");
        }
        this.id = id;
        this.caronaId = caronaId;
        this.passageiroId = passageiroId;
        this.status = status;
    }

    public static Solicitacao nova(String id, String caronaId, String passageiroId) {
        return new Solicitacao(id, caronaId, passageiroId, StatusSolicitacao.PENDENTE);
    }

    /**
     * Recria uma solicitação já salva, usada pelos repositórios.
     */
    public static Solicitacao restaurar(String id, String caronaId, String passageiroId, StatusSolicitacao status) {
        return new Solicitacao(id, caronaId, passageiroId, status);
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
     * Uma solicitação ativa impede o mesmo passageiro de pedir vaga de novo na mesma carona.
     */
    public boolean ativa() {
        return status != StatusSolicitacao.RECUSADA;
    }

    public boolean ehDoPassageiro(String usuarioId) {
        return passageiroId.equals(usuarioId);
    }

    private void exigirPendente() {
        if (status != StatusSolicitacao.PENDENTE) {
            throw new RegraVioladaException("Esta solicitação já foi respondida.");
        }
    }

    public String id() {
        return id;
    }

    public String caronaId() {
        return caronaId;
    }

    public String passageiroId() {
        return passageiroId;
    }

    public StatusSolicitacao status() {
        return status;
    }
}
