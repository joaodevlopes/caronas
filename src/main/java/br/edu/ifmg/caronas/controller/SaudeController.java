package br.edu.ifmg.caronas.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rota para conferir se o sistema está no ar.
 */
@RestController
@Tag(name = "Sistema", description = "Situação do sistema")
public class SaudeController {

    @GetMapping("/saude")
    @Operation(summary = "Confere se o sistema está no ar")
    public Map<String, String> saude() {
        return Map.of("status", "ok");
    }
}
