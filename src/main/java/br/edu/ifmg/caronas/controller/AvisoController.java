package br.edu.ifmg.caronas.controller;

import br.edu.ifmg.caronas.dto.AvisoResponse;
import br.edu.ifmg.caronas.service.AvisoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rota dos avisos de um usuário, como "Seu pedido foi aprovado".
 *
 * <p>Só traduz HTTP para o {@link AvisoService}. Nenhuma regra fica aqui.
 */
@RestController
@Tag(name = "Avisos", description = "Avisos gerados pelos eventos das caronas")
public class AvisoController {

    private final AvisoService avisoService;

    public AvisoController(AvisoService avisoService) {
        this.avisoService = avisoService;
    }

    @GetMapping("/usuarios/{usuarioId}/avisos")
    @Operation(summary = "Lista os avisos de um usuário, do mais novo para o mais antigo")
    public List<AvisoResponse> listar(@PathVariable String usuarioId) {
        return avisoService.listarDoUsuario(usuarioId).stream().map(AvisoResponse::de).toList();
    }
}
