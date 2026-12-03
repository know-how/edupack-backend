package com.edupack;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test that the full application context (all modules, Flyway V1-V6,
 * Hibernate validate, security chain) boots. Requires the same PostgreSQL test
 * database as {@link AuthPipelineIntegrationTest}.
 */
@SpringBootTest(properties = {
        "spring.profiles.active=test",
        "spring.main.allow-circular-references=true",
        "jwt.secret=edupack-integration-test-secret-0123456789abcdef-very-long-256bit",
        "openai.api.key="
})
class EdupackApplicationTests {

	@Test
	void contextLoads() {
	}

}
