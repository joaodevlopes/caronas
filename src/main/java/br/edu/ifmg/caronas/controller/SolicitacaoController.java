package br.edu.ifmg.caronas.controller;

import br.edu.ifmg.caronas.dto.RespostaDoMotoristaRequest;
import br.edu.ifmg.caronas.dto.SolicitacaoResponse;
import br.edu.ifmg.caronas.service.SolicitacaoService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas para o motorista responder a um pedido de vaga.
 */
@RestController
@RequestMapping("/solicitacoes")
public class SolicitacaoController {

    private final SolicitacaoService solicitacaoService;

    public SolicitacaoController(SolicitacaoService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    @PostMapping("/{id}/aprovar")
    public SolicitacaoResponse aprovar(@PathVariable String id, @RequestBody RespostaDoMotoristaRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.aprovar(id, pedido.motoristaId()));
    }

    @PostMapping("/{id}/recusar")
    public SolicitacaoResponse recusar(@PathVariable String id, @RequestBody RespostaDoMotoristaRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.recusar(id, pedido.motoristaId()));
    }
}
