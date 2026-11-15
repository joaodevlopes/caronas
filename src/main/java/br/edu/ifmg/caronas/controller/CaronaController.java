package br.edu.ifmg.caronas.controller;

import br.edu.ifmg.caronas.dto.CaronaResponse;
import br.edu.ifmg.caronas.dto.NovaCaronaRequest;
import br.edu.ifmg.caronas.dto.PedidoDeVagaRequest;
import br.edu.ifmg.caronas.dto.SolicitacaoResponse;
import br.edu.ifmg.caronas.service.CaronaService;
import br.edu.ifmg.caronas.service.SolicitacaoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas de caronas. Só traduz HTTP para os services: nenhuma regra fica aqui.
 */
@RestController
@RequestMapping("/caronas")
public class CaronaController {

    private final CaronaService caronaService;
    private final SolicitacaoService solicitacaoService;

    public CaronaController(CaronaService caronaService, SolicitacaoService solicitacaoService) {
        this.caronaService = caronaService;
        this.solicitacaoService = solicitacaoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CaronaResponse publicar(@RequestBody NovaCaronaRequest pedido) {
        return CaronaResponse.de(caronaService.publicar(
                pedido.motoristaId(), pedido.paradas(), pedido.saida(), pedido.vagas()));
    }

    @GetMapping
    public List<CaronaResponse> listar() {
        return caronaService.listarTodas().stream().map(CaronaResponse::de).toList();
    }

    @GetMapping("/{id}")
    public CaronaResponse buscar(@PathVariable String id) {
        return CaronaResponse.de(caronaService.buscarPorId(id));
    }

    @PostMapping("/{id}/solicitacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoResponse pedirVaga(@PathVariable String id, @RequestBody PedidoDeVagaRequest pedido) {
        return SolicitacaoResponse.de(solicitacaoService.solicitarVaga(id, pedido.passageiroId()));
    }

    @GetMapping("/{id}/solicitacoes")
    public List<SolicitacaoResponse> listarPedidos(@PathVariable String id) {
        return solicitacaoService.listarPorCarona(id).stream().map(SolicitacaoResponse::de).toList();
    }
}
