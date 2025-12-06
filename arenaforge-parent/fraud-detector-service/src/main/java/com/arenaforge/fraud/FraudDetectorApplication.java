package com.arenaforge.fraud;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class FraudDetectorApplication {

    @Autowired private KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<String, Long> lastTime = new HashMap<>();
    private final Map<String, Double> lastX = new HashMap<>();
    private final Map<String, Double> lastY = new HashMap<>();

    public static void main(String[] args) {
        SpringApplication.run(FraudDetectorApplication.class, args);
    }

    @KafkaListener(topics = "player-actions")
    public void detectSpeedHack(String msg) {
        try {
            JsonNode action = mapper.readTree(msg);
            String playerId = action.get("playerId").asText();
            double x = action.get("x").asDouble();
            double y = action.get("y").asDouble();
            long now = System.currentTimeMillis();

            if (lastTime.containsKey(playerId)) {
                long dt = now - lastTime.get(playerId);
                double dx = x - lastX.get(playerId);
                double dy = y - lastY.get(playerId);
                double speed = Math.sqrt(dx*dx + dy*dy) / (dt / 1000.0);

                if (speed > 1000) {
                    kafka.send("bans", playerId, "SPEEDHACK_DETECTED");
                    System.out.println("BANIDO: " + playerId + " - velocidade: " + speed);
                }
            }

            lastTime.put(playerId, now);
            lastX.put(playerId, x);
            lastY.put(playerId, y);
        } catch (Exception e) {
            // silencioso
        }
    }
}
