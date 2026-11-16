package br.edu.ifmg.caronas.controller;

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
 * Rotas de caronas: publicar, listar e ver uma carona.
 *
 * <p>Só traduz HTTP para o {@link CaronaService}. Nenhuma regra fica aqui.
 */
@RestController
@RequestMapping("/caronas")
@Tag(name = "Caronas", description = "Publicar e consultar caronas")
public class CaronaController {

    private final CaronaService caronaService;

    public CaronaController(CaronaService caronaService) {
        this.caronaService = caronaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Motorista publica uma carona",
            description = "A carona nasce ABERTA, com todas as vagas livres. Recusa sem motorista, sem horário, "
                    + "com menos de 2 paradas ou com menos de 1 vaga.")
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
}
