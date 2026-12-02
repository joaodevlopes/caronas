package br.edu.ifmg.caronas.service.evento;

/**
 * Padrão Observer: o observador. Quem quer reagir aos eventos implementa esta interface.
 *
 * <p>Para criar uma forma nova de aviso (SMS, push), basta uma classe nova com {@code @Component}
 * que implemente esta interface. Os services não mudam.
 */
public interface OuvinteDeEventos {

    void quandoAcontecer(EventoDaCarona evento);
}
