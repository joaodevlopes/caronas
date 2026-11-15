package br.edu.ifmg.caronas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.EstadoCarona;
import br.edu.ifmg.caronas.exception.NaoEncontradoException;
import br.edu.ifmg.caronas.repository.CaronaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Teste inicial. Os testes das regras de publicação entram na tarefa "Implementar publicar carona".
 */
@ExtendWith(MockitoExtension.class)
class CaronaServiceTest {

    @Mock
    private CaronaRepository caronas;

    @Test
    void publicarSalvaCaronaAbertaComAsVagasInformadas() {
        CaronaService service = new CaronaService(caronas);

        Carona carona = service.publicar("ana", List.of("Neves", "Venda Nova", "Centro"),
                LocalDateTime.of(2026, 11, 20, 7, 0), 3);

        assertEquals(EstadoCarona.ABERTA, carona.getEstado());
        assertEquals(3, carona.vagasLivres());
        verify(caronas).save(carona);
    }

    @Test
    void buscarCaronaInexistenteDaErro() {
        when(caronas.findById("c9")).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> new CaronaService(caronas).buscarPorId("c9"));
    }
}
