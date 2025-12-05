package com.arenaforge.matchmaking.handler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class GameHandler {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper mapper;

    @MessageMapping("/move")
    @SendTo("/topic/positions")
    public String handleMove(String message) throws Exception {
        JsonNode json = mapper.readTree(message);
        String playerId = json.get("playerId").asText();

        // Envia para o Kafka (combat-engine vai consumir depois)
        kafkaTemplate.send("player-actions", playerId, message);

        // Echo imediato para todos os clientes (efeito instantâneo)
        return message;
    }
}
