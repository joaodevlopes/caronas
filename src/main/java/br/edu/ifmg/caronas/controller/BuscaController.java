package br.edu.ifmg.caronas.controller;

import br.edu.ifmg.caronas.dto.CaronaResponse;
import br.edu.ifmg.caronas.service.BuscaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rota da busca de caronas pelo passageiro.
 *
 * <p>Só traduz HTTP para o {@link BuscaService}. Nenhuma regra fica aqui.
 */
@RestController
@Tag(name = "Busca", description = "Passageiro procura carona para o trajeto dele")
public class BuscaController {

    private final BuscaService buscaService;

    public BuscaController(BuscaService buscaService) {
        this.buscaService = buscaService;
    }

    @GetMapping("/caronas/busca")
    @Operation(summary = "Busca caronas que passam pela origem e depois pelo destino",
            description = "Só mostra caronas ABERTAS. Ordena por: horario (padrão, sai mais cedo primeiro), "
                    + "vagas (mais vagas livres primeiro), paradas (menos paradas primeiro) ou avaliacao "
                    + "(motorista com maior média primeiro).")
    public List<CaronaResponse> buscar(
            @Parameter(example = "Venda Nova") @RequestParam String origem,
            @Parameter(example = "Centro") @RequestParam String destino,
            @Parameter(example = "horario") @RequestParam(required = false) String ordenarPor) {
        return buscaService.buscar(origem, destino, ordenarPor).stream().map(CaronaResponse::de).toList();
    }
}
