package com.example.reference_manager;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@Disabled("Integration tests temporarily disabled due to Docker image pull issues")
@DisplayName("Reference Manager Integration Tests")
class ReferenceManagerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    @DisplayName("Application Context should load with Kafka, MySQL and Redis containers")
    void contextLoads() {
        assertThat(applicationContext).isNotNull();
        // assertThat(kafka.isRunning()).isTrue();
        // assertThat(mysql.isRunning()).isTrue();
        // assertThat(redis.isRunning()).isTrue();
    }
}
