package br.edu.ifmg.caronas.controller;

import br.edu.ifmg.caronas.dto.AvaliacaoRequest;
import br.edu.ifmg.caronas.dto.AvaliacaoResponse;
import br.edu.ifmg.caronas.dto.ReputacaoResponse;
import br.edu.ifmg.caronas.service.AvaliacaoService;
import br.edu.ifmg.caronas.service.NovaAvaliacao;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas de avaliação entre participantes e de reputação.
 *
 * <p>Só traduz HTTP para o {@link AvaliacaoService}. Nenhuma regra fica aqui.
 */
@RestController
@Tag(name = "Avaliações", description = "Avaliar participantes depois da viagem e ver a reputação")
public class AvaliacaoController {

    private final AvaliacaoService avaliacaoService;

    public AvaliacaoController(AvaliacaoService avaliacaoService) {
        this.avaliacaoService = avaliacaoService;
    }

    @PostMapping("/caronas/{caronaId}/avaliacoes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Participante avalia outro depois da viagem",
            description = "Só com a carona CONCLUIDA. Passageiro aprovado avalia o motorista, e o motorista avalia "
                    + "passageiros aprovados. Nota de 1 a 5, uma vez por pessoa em cada viagem.")
    public AvaliacaoResponse avaliar(@PathVariable String caronaId, @RequestBody AvaliacaoRequest pedido) {
        return AvaliacaoResponse.de(avaliacaoService.avaliar(caronaId,
                new NovaAvaliacao(pedido.avaliadorId(), pedido.avaliadoId(), pedido.nota(), pedido.comentario())));
    }

    @GetMapping("/usuarios/{usuarioId}/avaliacoes")
    @Operation(summary = "Média e avaliações recebidas por uma pessoa")
    public ReputacaoResponse reputacao(@PathVariable String usuarioId) {
        return ReputacaoResponse.de(avaliacaoService.reputacao(usuarioId));
    }
}
