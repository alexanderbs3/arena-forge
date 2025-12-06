    package com.arenaforge.matchmaking.handler;

    import com.fasterxml.jackson.databind.JsonNode;
    import com.fasterxml.jackson.databind.ObjectMapper;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.kafka.annotation.KafkaListener;
    import org.springframework.kafka.core.KafkaTemplate;
    import org.springframework.messaging.handler.annotation.MessageMapping;
    import org.springframework.messaging.simp.SimpMessagingTemplate;
    import org.springframework.stereotype.Controller;

    @Controller
    public class GameHandler {

        @Autowired private SimpMessagingTemplate messagingTemplate;
        @Autowired private KafkaTemplate<String, String> kafkaTemplate;
        @Autowired private ObjectMapper mapper;

        // Recebe ações do cliente e manda pro Kafka (input)
        @MessageMapping("/move")
        public void handleMove(String message) throws Exception {
            JsonNode json = mapper.readTree(message);
            String playerId = json.get("playerId").asText();
            kafkaTemplate.send("player-actions", playerId, message);
        }

        // Recebe estado oficial do combat-engine e manda pra todos os clientes
        @KafkaListener(topics = "game-state", groupId = "matchmaking-group")
        public void broadcastAuthoritativeState(String stateJson) {
            messagingTemplate.convertAndSend("/topic/positions", stateJson);
        }
    }
