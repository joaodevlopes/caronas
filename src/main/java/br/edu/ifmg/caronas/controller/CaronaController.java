package br.edu.ifmg.caronas.controller;

import br.edu.ifmg.caronas.dto.MotoristaRequest;
import br.edu.ifmg.caronas.dto.CaronaResponse;
import br.edu.ifmg.caronas.dto.NovaCaronaRequest;
import br.edu.ifmg.caronas.service.CaronaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * Rotas de caronas: publicar, listar, ver, cancelar, iniciar e concluir uma carona.
 *
 * <p>Só traduz HTTP para o {@link CaronaService}. Nenhuma regra fica aqui.
 */
@RestController
@RequestMapping("/caronas")
@Tag(name = "Caronas", description = "Publicar, consultar e mudar o estado das caronas")
public class CaronaController {

    private final CaronaService caronaService;

    public CaronaController(CaronaService caronaService) {
        this.caronaService = caronaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Motorista publica uma carona",
            description = "A carona nasce ABERTA, com todas as vagas livres. Recusa sem motorista, com horário no "
                    + "passado, com menos de 2 paradas, com parada repetida ou com menos de 1 vaga.")
    public CaronaResponse publicar(@RequestBody NovaCaronaRequest pedido) {
        return CaronaResponse.de(caronaService.publicar(
                pedido.motoristaId(), pedido.paradas(), pedido.saida(), pedido.vagas()));
    }

    @GetMapping
    @Operation(summary = "Lista todas as caronas")
    public List<CaronaResponse> listar() {
        return caronaService.listarTodas().stream().map(CaronaResponse::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Mostra uma carona", description = "Responde 404 se a carona não existe.")
    public CaronaResponse buscar(@PathVariable String id) {
        return CaronaResponse.de(caronaService.buscarPorId(id));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Motorista cancela a carona",
            description = "Só antes da viagem começar (ABERTA ou LOTADA). Os pedidos ativos são cancelados e "
                    + "cada passageiro recebe um aviso. Só o motorista pode cancelar (senão, 403).")
    public CaronaResponse cancelar(@PathVariable String id, @RequestBody MotoristaRequest pedido) {
        return CaronaResponse.de(caronaService.cancelar(id, pedido.motoristaId()));
    }

    @PostMapping("/{id}/iniciar")
    @Operation(summary = "Motorista começa a viagem",
            description = "A carona vai para EM_ANDAMENTO e não aceita mais pedidos nem desistências.")
    public CaronaResponse iniciar(@PathVariable String id, @RequestBody MotoristaRequest pedido) {
        return CaronaResponse.de(caronaService.iniciar(id, pedido.motoristaId()));
    }

    @PostMapping("/{id}/concluir")
    @Operation(summary = "Motorista termina a viagem", description = "Só vale com a carona EM_ANDAMENTO.")
    public CaronaResponse concluir(@PathVariable String id, @RequestBody MotoristaRequest pedido) {
        return CaronaResponse.de(caronaService.concluir(id, pedido.motoristaId()));
    }
}
