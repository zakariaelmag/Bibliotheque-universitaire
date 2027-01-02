package com.library.loanms.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    // Injecter l'horloge permet de fixer la date dans les tests.
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
