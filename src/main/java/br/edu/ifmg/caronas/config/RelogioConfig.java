package br.edu.ifmg.caronas.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Relógio do sistema. Os services pedem a hora a ele em vez de chamar {@code LocalDateTime.now()} direto,
 * e assim os testes conseguem usar um relógio parado numa data fixa.
 */
@Configuration
public class RelogioConfig {

    @Bean
    public Clock relogio() {
        return Clock.systemDefaultZone();
    }
}
