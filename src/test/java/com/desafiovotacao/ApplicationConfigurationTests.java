package com.desafiovotacao;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:configured;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=configured_user",
        "spring.datasource.password=configured_password",
        "server.port=9090"
})
class ApplicationConfigurationTests {

    @Autowired
    private Environment environment;

    @Test
    void datasourceAndServerPortAreConfigurable() {
        assertThat(environment.getProperty("spring.datasource.url")).contains("jdbc:h2:mem:configured");
        assertThat(environment.getProperty("spring.datasource.username")).isEqualTo("configured_user");
        assertThat(environment.getProperty("spring.datasource.password")).isEqualTo("configured_password");
        assertThat(environment.getProperty("server.port")).isEqualTo("9090");
    }
}
