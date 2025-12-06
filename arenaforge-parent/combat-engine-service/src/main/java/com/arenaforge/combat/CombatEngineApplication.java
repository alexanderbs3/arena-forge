package com.arenaforge.combat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.KTable;
import org.apache.kafka.streams.kstream.Materialized;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Properties;

@SpringBootApplication
public class CombatEngineApplication {

    private static final String INPUT_TOPIC = "player-actions";
    private static final String OUTPUT_TOPIC = "game-state";
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) {
        SpringApplication.run(CombatEngineApplication.class, args);

        Properties props = new Properties();
        props.put("bootstrap.servers", "kafka:9092");
        props.put("application.id", "combat-engine-v1");
        props.put("default.key.serde", Serdes.String().getClass().getName());
        props.put("default.value.serde", Serdes.String().getClass().getName());

        StreamsBuilder builder = new StreamsBuilder();
        KStream<String, String> actions = builder.stream(INPUT_TOPIC);

        KTable<String, String> gameState = actions
            .groupByKey()
            .aggregate(
                () -> "{\"players\":{}}",
                (key, value, aggregate) -> {
                    try {
                        JsonNode action = mapper.readTree(value);
                        ObjectNode state = (ObjectNode) mapper.readTree(aggregate);
                        ObjectNode players = (ObjectNode) state.get("players");

                        if (!players.has(key)) {
                            ObjectNode p = mapper.createObjectNode();
                            p.put("x", 400 + Math.random() * 400 - 200);
                            p.put("y", 300 + Math.random() * 400 - 200);
                            p.put("life", 100);
                            players.set(key, p);
                        }

                        ObjectNode player = (ObjectNode) players.get(key);
                        player.put("x", action.get("x").asInt());
                        player.put("y", action.get("y").asInt());

                        return mapper.writeValueAsString(state);
                    } catch (Exception e) {
                        return aggregate;
                    }
                },
                Materialized.with(Serdes.String(), Serdes.String())
            );

        gameState.toStream().to(OUTPUT_TOPIC);

        KafkaStreams streams = new KafkaStreams(builder.build(), props);
        streams.start();

        Runtime.getRuntime().addShutdownHook(new Thread(streams::close));
    }
}
