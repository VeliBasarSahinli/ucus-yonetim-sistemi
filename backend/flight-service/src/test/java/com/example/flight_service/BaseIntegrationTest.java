package com.example.flight_service;

import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class BaseIntegrationTest {

    // @Container
    // @ServiceConnection
    // static KafkaContainer kafka = new
    // KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.0"));
    //
    // @Container
    // @ServiceConnection(name = "redis")
    // @SuppressWarnings("resource")
    // static GenericContainer<?> redis = new
    // GenericContainer<>(DockerImageName.parse("redis:7.2-alpine"))
    // .withExposedPorts(6379);
}
