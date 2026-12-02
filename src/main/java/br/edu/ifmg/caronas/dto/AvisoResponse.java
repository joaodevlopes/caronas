package br.edu.ifmg.caronas.dto;

import br.edu.ifmg.caronas.entity.Aviso;
import java.time.LocalDateTime;

/**
 * JSON devolvido com um aviso para o usuário.
 */
public record AvisoResponse(String titulo, String mensagem, String caronaId, LocalDateTime criadoEm) {

    public static AvisoResponse de(Aviso aviso) {
        return new AvisoResponse(aviso.getTitulo(), aviso.getMensagem(), aviso.getCaronaId(), aviso.getCriadoEm());
    }
}
