package com.arenaforge.bots;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;
import reactor.core.publisher.Flux;

import java.net.URI;
import java.time.Duration;
import java.util.Random;

@SpringBootApplication
public class BotClient implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(BotClient.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        ReactorNettyWebSocketClient client = new ReactorNettyWebSocketClient();
        Random random = new Random();
        // Usar um ID de bot mais exclusivo
        String botId = "BOT_" + random.nextInt(9999) + "_" + System.currentTimeMillis() % 1000;

        // O bot se conecta ao Gateway no endpoint /ws
        client.execute(
                URI.create("ws://gateway-service:8080/ws"),
                session -> session.send(
                        Flux.interval(Duration.ofMillis(150))
                                .map(tick -> {
                                    // Geração de movimento randômico
                                    int x = 100 + random.nextInt(800);
                                    int y = 100 + random.nextInt(400);
                                    // Mensagem JSON no formato de ação do jogador
                                    return session.textMessage("{\"playerId\":\"" + botId + "\",\"x\":" + x + ",\"y\":" + y + "}");
                                })
                ).then()
        ).block();
    }
}