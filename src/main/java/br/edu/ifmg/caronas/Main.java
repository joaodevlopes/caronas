package br.edu.ifmg.caronas;

import br.edu.ifmg.caronas.adaptadores.web.ApiWeb;

/**
 * Ponto de entrada do sistema.
 *
 * <p>É aqui que as peças são criadas e ligadas umas às outras (injeção de dependência manual).
 * Quando existirem repositórios e serviços, eles serão instanciados aqui e passados para a API.
 */
public final class Main {

    private static final int PORTA = 7070;

    private Main() {
    }

    public static void main(String[] args) {
        ApiWeb.criar().start(PORTA);
    }
}
