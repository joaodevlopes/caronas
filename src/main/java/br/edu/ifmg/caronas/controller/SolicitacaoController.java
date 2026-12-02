package br.edu.ifmg.caronas.controller;

import br.edu.ifmg.caronas.dto.PassageiroRequest;
import br.edu.ifmg.caronas.dto.PedidoDeVagaRequest;
import br.edu.ifmg.caronas.dto.RespostaDoMotoristaRequest;
import br.edu.ifmg.caronas.dto.SolicitacaoResponse;
import br.edu.ifmg.caronas.service.SolicitacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas de pedidos de vaga: o passageiro pede ou desiste, e o motorista aprova ou recusa.
 *
 * <p>Só traduz HTTP para o {@link SolicitacaoService}. Nenhuma regra fica aqui.
 */
@RestController
@Tag(name = "Pedidos de vaga", description = "Pedir vaga, responder ao pedido e desistir")
public class SolicitacaoController {

    private final SolicitacaoService solicitacaoService;

    public SolicitacaoController(SolicitacaoService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    @PostMapping("/caronas/{caronaId}/solicitacoes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Passageiro pede uma vaga",
            description = "O pedido fica PENDENTE. Recusa se quem pede é o motorista, se a carona não está "
                    + "aberta ou se o passageiro já tem pedido ativo nela.")
    public SolicitacaoResponse pedirVaga(@PathVariable String caronaId, @RequestBody PedidoDeVagaRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.solicitarVaga(caronaId, pedido.passageiroId()));
    }

    @GetMapping("/caronas/{caronaId}/solicitacoes")
    @Operation(summary = "Lista os pedidos de vaga de uma carona")
    public List<SolicitacaoResponse> listarDaCarona(@PathVariable String caronaId) {
        return solicitacaoService.listarPorCarona(caronaId).stream().map(SolicitacaoResponse::de).toList();
    }

    @PostMapping("/solicitacoes/{id}/aprovar")
    @Operation(summary = "Motorista aprova o pedido",
            description = "Ocupa uma vaga. Se era a última, a carona fica LOTADA. Só o motorista da carona "
                    + "pode aprovar (senão, 403).")
    public SolicitacaoResponse aprovar(@PathVariable String id, @RequestBody RespostaDoMotoristaRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.aprovar(id, pedido.motoristaId()));
    }

    @PostMapping("/solicitacoes/{id}/recusar")
    @Operation(summary = "Motorista recusa o pedido",
            description = "Não mexe nas vagas. Só o motorista da carona pode recusar (senão, 403).")
    public SolicitacaoResponse recusar(@PathVariable String id, @RequestBody RespostaDoMotoristaRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.recusar(id, pedido.motoristaId()));
    }

    @PostMapping("/solicitacoes/{id}/cancelar")
    @Operation(summary = "Passageiro desiste do pedido",
            description = "Se o pedido estava aprovado, a vaga volta para a carona (LOTADA volta a ser ABERTA). "
                    + "Não vale depois que a viagem começa. Só quem fez o pedido pode desistir (senão, 403).")
    public SolicitacaoResponse cancelar(@PathVariable String id, @RequestBody PassageiroRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.cancelar(id, pedido.passageiroId()));
    }
}
