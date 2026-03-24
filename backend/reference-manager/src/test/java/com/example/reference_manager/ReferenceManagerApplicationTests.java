package com.example.reference_manager;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = { "reference.events", "error.logs" })
@DirtiesContext
class ReferenceManagerApplicationTests {

	@org.springframework.boot.test.mock.mockito.MockBean
	private org.springframework.data.redis.connection.RedisConnectionFactory redisConnectionFactory;

	@Test
	void contextLoads() {
	}

}
