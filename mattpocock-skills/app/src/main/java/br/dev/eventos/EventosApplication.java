package br.dev.eventos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

@SpringBootApplication
public class EventosApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventosApplication.class, args);
    }

    /**
     * Relógio da aplicação. É um bean para que os testes possam injetar um
     * relógio controlável e exercitar a expiração sem sleeps.
     */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
