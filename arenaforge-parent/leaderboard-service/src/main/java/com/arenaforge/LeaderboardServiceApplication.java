package com.arenaforge;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.PostConstruct;
import java.util.*;

@SpringBootApplication
@RestController
public class LeaderboardServiceApplication {

    @Autowired private RedisTemplate<String, String> redis;
    @Autowired private ObjectMapper mapper;
    private ZSetOperations<String, String> zSet;

    @PostConstruct
    public void init() {
        this.zSet = redis.opsForZSet();
    }

    public static void main(String[] args) {
        SpringApplication.run(LeaderboardServiceApplication.class, args);
    }

    @KafkaListener(topics = "game-state")
    public void updateLeaderboard(String stateJson) {
        try {
            JsonNode state = mapper.readTree(stateJson);
            JsonNode kills = state.path("kills");
            kills.fields().forEachRemaining(entry -> {
                String playerId = entry.getKey();
                int score = entry.getValue().asInt(0);
                zSet.add("leaderboard", playerId, score);
            });
        } catch (Exception e) {
            // silencioso
        }
    }

    @GetMapping("/api/leaderboard")
    public List<Map<String, Object>> getLeaderboard() {
        Set<ZSetOperations.TypedTuple<String>> top = zSet.reverseRangeWithScores("leaderboard", 0, 9);
        List<Map<String, Object>> result = new ArrayList<>();
        if (top != null) {
            for (ZSetOperations.TypedTuple<String> tuple : top) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("player", tuple.getValue());
                entry.put("kills", tuple.getScore() != null ? tuple.getScore().intValue() : 0);
                result.add(entry);
            }
        }
        return result;
    }
}