package br.edu.ifmg.caronas.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.CaronaRepository;
import br.edu.ifmg.caronas.dominio.EstadoCarona;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Teste inicial. Os testes das regras de publicação entram na tarefa "Implementar publicar carona".
 */
@ExtendWith(MockitoExtension.class)
class PublicarCaronaTest {

    @Mock
    private CaronaRepository caronas;

    @Test
    void salvaCaronaAbertaComAsVagasInformadas() {
        Carona carona = new PublicarCarona(caronas)
                .executar("ana", List.of("Neves", "Venda Nova", "Centro"), LocalDateTime.of(2026, 11, 20, 7, 0), 3);

        assertEquals(EstadoCarona.ABERTA, carona.estado());
        assertEquals(3, carona.vagasLivres());
        verify(caronas).salvar(carona);
    }
}
