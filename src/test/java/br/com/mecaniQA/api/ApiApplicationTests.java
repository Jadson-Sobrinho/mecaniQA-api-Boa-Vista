package br.com.mecaniQA.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Sobe o contexto completo do Spring (JPA + MySQL). Como o DataSource exige um
 * MySQL acessível, só roda quando TEST_DB_URL estiver definido (ver MySqlIntegrationTest).
 */
@SpringBootTest(properties = {
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=file:database/schema.sql"
})
@EnabledIfEnvironmentVariable(named = "TEST_DB_URL", matches = ".+")
class ApiApplicationTests {

    @Test
    void contextLoads() {
    }
}
