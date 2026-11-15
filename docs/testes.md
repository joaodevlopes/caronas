# Como escrever testes

Regra da equipe: **quem faz a funcionalidade escreve os testes dela.** PR sem teste volta para ajuste.

## Onde fica o teste

O teste fica no mesmo pacote da classe testada, só que dentro de `src/test`.

```text
src/main/java/br/edu/ifmg/caronas/entity/Carona.java
src/test/java/br/edu/ifmg/caronas/entity/CaronaTest.java
```

## Modelo para copiar

Todo teste segue 3 passos: **preparar**, **agir** e **conferir**.

```java
package br.edu.ifmg.caronas.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CaronaTest {

    @Test
    void reservarVagaDiminuiVagasLivres() {
        // preparar: monta o cenário
        Carona carona = new Carona(3);

        // agir: chama o que está sendo testado
        carona.reservarVaga();

        // conferir: verifica o resultado
        assertEquals(2, carona.vagasLivres());
    }

    @Test
    void naoPermiteReservarSemVaga() {
        Carona carona = new Carona(1);
        carona.reservarVaga();

        assertThrows(SemVagaException.class, () -> carona.reservarVaga());
    }
}
```

`Carona`, `reservarVaga` e `SemVagaException` são só exemplos. Troque pelos nomes reais da sua parte.

## O que testar

Para cada regra da sua funcionalidade, escreva pelo menos:

- **um teste do caminho certo:** a regra é cumprida e tudo funciona;
- **um teste do caminho errado:** a regra é quebrada e o sistema recusa.

Exemplo: a regra "não passar do número de vagas" tem um teste reservando com vaga livre e outro reservando sem vaga.

O nome do método diz o que o teste confere, como `naoPermiteReservarSemVaga`. Quem lê o nome entende a regra sem abrir o código.

## Mock: quando a classe depende de outra

Use mock quando a classe testada precisa de banco, aviso ou outra parte externa. O mock é um objeto falso que finge ser essa parte, para o teste não depender dela.

```java
@ExtendWith(MockitoExtension.class)
class SolicitarVagaTest {

    @Mock
    private CaronaRepository repositorio;

    @Test
    void salvaCaronaDepoisDeAprovarVaga() {
        Carona carona = new Carona(2);
        when(repositorio.buscarPorId(1L)).thenReturn(carona);

        new SolicitarVaga(repositorio).executar(1L);

        verify(repositorio).salvar(carona);
    }
}
```

- `when(...).thenReturn(...)` diz o que o mock responde.
- `verify(...)` confere se o mock foi chamado.

## TDD: teste antes do código

O enunciado exige TDD e cobra a prova no histórico do Git. Faça nesta ordem:

1. Escreva o teste. Ele falha, porque o código ainda não existe.
2. Faça o commit do teste: `git commit -m "test: adiciona teste de reserva sem vaga"`.
3. Escreva o mínimo de código para o teste passar.
4. Faça o commit do código: `git commit -m "feat: impede reserva sem vaga"`.
5. Melhore o código, se precisar, com os testes passando: `git commit -m "refactor: ..."`.

O professor confere se o commit `test:` aparece antes do `feat:`.

## Como rodar

```bash
mvn test
```

Roda só os testes.

```bash
mvn verify
```

Roda os testes, o Checkstyle e a regra de cobertura. Abra `target/site/jacoco/index.html` no navegador para ver quais linhas os testes executaram. Linha vermelha não foi testada.

## Regra de cobertura

O build falha se os testes executarem menos de 70% das linhas dos pacotes `entity` e `service`. O GitHub Actions roda o mesmo comando em cada PR, então um PR que derruba a cobertura aparece com erro e não entra na `main`.

Se o seu build falhar com `Coverage checks have not been met`, abra o relatório do JaCoCo, ache as linhas vermelhas da sua parte e escreva os testes que faltam.

## Código gerado por IA

Se a IA escreveu o código, você escreve ou revisa o teste e precisa entender o que ele confere. Na defesa, o professor pode pedir que você explique qualquer teste.
