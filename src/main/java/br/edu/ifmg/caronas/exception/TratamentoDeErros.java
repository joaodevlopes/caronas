package br.edu.ifmg.caronas.exception;

import br.edu.ifmg.caronas.dto.ErroResponse;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Transforma cada tipo de erro em uma resposta HTTP com mensagem, num lugar só.
 * Assim os controllers não precisam de try/catch.
 */
@RestControllerAdvice
public class TratamentoDeErros {

    @ExceptionHandler(RegraVioladaException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse regraViolada(RegraVioladaException erro) {
        return new ErroResponse(erro.getMessage());
    }

    @ExceptionHandler(NaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErroResponse naoEncontrado(NaoEncontradoException erro) {
        return new ErroResponse(erro.getMessage());
    }

    @ExceptionHandler(AcessoNegadoException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErroResponse acessoNegado(AcessoNegadoException erro) {
        return new ErroResponse(erro.getMessage());
    }

    /**
     * Duas pessoas mudaram a mesma carona ao mesmo tempo (trava otimista com {@code @Version}).
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResponse alteradaAoMesmoTempo() {
        return new ErroResponse("A carona foi alterada por outra pessoa ao mesmo tempo. Confira e tente de novo.");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse jsonInvalido() {
        return new ErroResponse("JSON inválido. Confira os campos e o formato da data, como 2026-11-20T07:00.");
    }
}
