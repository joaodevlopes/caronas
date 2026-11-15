package br.edu.ifmg.caronas.aplicacao;

import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.CaronaRepository;
import br.edu.ifmg.caronas.dominio.EstadoCarona;
import br.edu.ifmg.caronas.dominio.RegraVioladaException;
import br.edu.ifmg.caronas.dominio.Solicitacao;
import br.edu.ifmg.caronas.dominio.SolicitacaoRepository;
import java.util.UUID;

/**
 * Passageiro pede uma vaga em uma carona. O pedido fica pendente até o motorista responder.
 */
public class SolicitarVaga {

    private final CaronaRepository caronas;
    private final SolicitacaoRepository solicitacoes;

    public SolicitarVaga(CaronaRepository caronas, SolicitacaoRepository solicitacoes) {
        this.caronas = caronas;
        this.solicitacoes = solicitacoes;
    }

    public Solicitacao executar(String caronaId, String passageiroId) {
        Carona carona = caronas.buscarPorId(caronaId)
                .orElseThrow(() -> new NaoEncontradoException("Carona não encontrada."));

        if (carona.ehMotorista(passageiroId)) {
            throw new RegraVioladaException("O motorista não pode pedir vaga na própria carona.");
        }
        if (carona.estado() != EstadoCarona.ABERTA) {
            throw new RegraVioladaException("A carona está " + carona.estado().descricao() + ".");
        }
        boolean jaPediu = solicitacoes.listarPorCarona(caronaId).stream()
                .anyMatch(existente -> existente.ehDoPassageiro(passageiroId) && existente.ativa());
        if (jaPediu) {
            throw new RegraVioladaException("Você já pediu vaga nesta carona.");
        }

        Solicitacao solicitacao = Solicitacao.nova(UUID.randomUUID().toString(), caronaId, passageiroId);
        solicitacoes.salvar(solicitacao);
        return solicitacao;
    }
}
