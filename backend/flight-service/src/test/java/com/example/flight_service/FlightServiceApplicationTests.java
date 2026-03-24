package com.example.flight_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = { "flight.events", "reference.events", "error.logs" })
@DirtiesContext
@org.testcontainers.junit.jupiter.Testcontainers
@org.junit.jupiter.api.Disabled("Requires Docker environment")
class FlightServiceApplicationTests {

	@org.springframework.boot.testcontainers.service.connection.ServiceConnection
	static org.testcontainers.containers.MySQLContainer<?> mysql = new org.testcontainers.containers.MySQLContainer<>(
			"mysql:8.0");

	@org.springframework.boot.test.mock.mockito.MockBean
	private org.springframework.data.redis.connection.RedisConnectionFactory redisConnectionFactory;

	@Test
	void contextLoads() {
	}

}
