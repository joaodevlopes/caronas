package br.edu.ifmg.caronas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada do sistema. O Spring encontra os controllers, services e repositories
 * nas pastas abaixo desta e liga uns aos outros sozinho.
 */
@SpringBootApplication
@SuppressWarnings("PMD.UseUtilityClass") // O Spring precisa criar um objeto desta classe; não pode ser utilitária.
public class CaronasApplication {

    public static void main(String[] args) {
        SpringApplication.run(CaronasApplication.class, args);
    }
}
