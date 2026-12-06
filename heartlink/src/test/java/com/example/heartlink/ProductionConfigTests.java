package com.example.heartlink;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.support.ResourcePropertySource;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The docker profile must not fall back to the development JWT secret or DB password. */
class ProductionConfigTests {
    private StandardEnvironment dockerEnvironment() throws IOException {
        var env = new StandardEnvironment();
        env.getPropertySources().addFirst(new ResourcePropertySource("classpath:application-docker.properties"));
        return env;
    }

    @Test
    void dockerProfileHasNoDefaultJwtSecret() throws IOException {
        var binder = Binder.get(dockerEnvironment());
        assertThatThrownBy(() -> binder.bind("app.jwt.secret", String.class))
                .hasStackTraceContaining("JWT_SECRET");
    }

    @Test
    void dockerProfileHasNoDefaultDatabasePassword() throws IOException {
        var binder = Binder.get(dockerEnvironment());
        assertThatThrownBy(() -> binder.bind("spring.datasource.password", String.class))
                .hasStackTraceContaining("DB_PASSWORD");
    }

    @Test
    void dockerProfileStillPointsAtComposeServices() throws IOException {
        var env = dockerEnvironment();
        assertThat(env.getProperty("spring.datasource.url")).contains("postgres:5432");
    }
}
