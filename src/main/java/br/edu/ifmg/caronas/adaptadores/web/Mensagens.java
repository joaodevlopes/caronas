package br.edu.ifmg.caronas.adaptadores.web;

import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.Solicitacao;
import java.util.List;

/**
 * Formato do JSON que entra e sai da API. Separado do domínio para a API poder mudar sem mexer nas regras.
 */
final class Mensagens {

    private Mensagens() {
    }

    record NovaCarona(String motoristaId, List<String> paradas, String saida, int vagas) {
    }

    record PedidoDeVaga(String passageiroId) {
    }

    record RespostaDoMotorista(String motoristaId) {
    }

    record Erro(String mensagem) {
    }

    record CaronaJson(String id, String motoristaId, List<String> paradas, String saida, int vagasTotais,
            int vagasLivres, String estado) {

        static CaronaJson de(Carona carona) {
            return new CaronaJson(carona.id(), carona.motoristaId(), carona.rota().paradas(),
                    carona.saida().toString(), carona.vagas().total(), carona.vagasLivres(), carona.estado().name());
        }
    }

    record SolicitacaoJson(String id, String caronaId, String passageiroId, String status) {

        static SolicitacaoJson de(Solicitacao solicitacao) {
            return new SolicitacaoJson(solicitacao.id(), solicitacao.caronaId(), solicitacao.passageiroId(),
                    solicitacao.status().name());
        }
    }
}
