package br.edu.ifmg.caronas.controller;

import br.edu.ifmg.caronas.dto.PedidoDeVagaRequest;
import br.edu.ifmg.caronas.dto.RespostaDoMotoristaRequest;
import br.edu.ifmg.caronas.dto.SolicitacaoResponse;
import br.edu.ifmg.caronas.service.SolicitacaoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas de pedidos de vaga: o passageiro pede, e o motorista aprova ou recusa.
 *
 * <p>Só traduz HTTP para o {@link SolicitacaoService}. Nenhuma regra fica aqui.
 */
@RestController
public class SolicitacaoController {

    private final SolicitacaoService solicitacaoService;

    public SolicitacaoController(SolicitacaoService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    @PostMapping("/caronas/{caronaId}/solicitacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoResponse pedirVaga(@PathVariable String caronaId, @RequestBody PedidoDeVagaRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.solicitarVaga(caronaId, pedido.passageiroId()));
    }

    @GetMapping("/caronas/{caronaId}/solicitacoes")
    public List<SolicitacaoResponse> listarDaCarona(@PathVariable String caronaId) {
        return solicitacaoService.listarPorCarona(caronaId).stream().map(SolicitacaoResponse::de).toList();
    }

    @PostMapping("/solicitacoes/{id}/aprovar")
    public SolicitacaoResponse aprovar(@PathVariable String id, @RequestBody RespostaDoMotoristaRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.aprovar(id, pedido.motoristaId()));
    }

    @PostMapping("/solicitacoes/{id}/recusar")
    public SolicitacaoResponse recusar(@PathVariable String id, @RequestBody RespostaDoMotoristaRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.recusar(id, pedido.motoristaId()));
    }
}
