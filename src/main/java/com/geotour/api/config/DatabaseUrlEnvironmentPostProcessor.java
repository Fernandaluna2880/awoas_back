package com.geotour.api.config;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URLDecoder;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Permite usar la variable que provee Railway (DATABASE_PRIVATE_URL o DATABASE_URL)
 * con formato postgresql://usuario:clave@host:puerto/db y traducirla a los
 * properties JDBC que espera Spring Boot.
 *
 * Se ejecuta antes de crear el DataSource. Si DATABASE_PRIVATE_URL o
 * DATABASE_URL estan definidas, tienen prioridad sobre SPRING_DATASOURCE_*.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String SOURCE_NAME = "railwayDatabaseUrl";
    private static final Log log = LogFactory.getLog(DatabaseUrlEnvironmentPostProcessor.class);

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        // DATABASE_URL tiene prioridad sobre DATABASE_PRIVATE_URL.
        String[] keys = {"DATABASE_URL", "DATABASE_PRIVATE_URL"};

        for (String key : keys) {
            String candidate = rawValue(environment, key);
            if (candidate == null || candidate.isBlank()) {
                continue;
            }

            String raw = candidate.trim();
            Map<String, Object> props = new HashMap<>();

            if (raw.startsWith("jdbc:")) {
                props.put("spring.datasource.url", raw);
            } else {
                ParsedUrl parsed = parse(raw);
                if (parsed == null) {
                    // Referencia sin resolver o formato desconocido: probar la siguiente.
                    continue;
                }
                props.put("spring.datasource.url", parsed.jdbcUrl());
                if (parsed.username() != null && !parsed.username().isEmpty()) {
                    props.put("spring.datasource.username", parsed.username());
                }
                if (parsed.password() != null) {
                    props.put("spring.datasource.password", parsed.password());
                }
            }

            log.info("Base de datos configurada desde la variable " + key);
            environment.getPropertySources().addFirst(new MapPropertySource(SOURCE_NAME, props));
            return;
        }
    }

    private ParsedUrl parse(String raw) {
        try {
            URI uri = URI.create(raw);
            String scheme = uri.getScheme();
            if (scheme == null) {
                return null;
            }
            if (!scheme.equalsIgnoreCase("postgres") && !scheme.equalsIgnoreCase("postgresql")) {
                return null;
            }

            String host = uri.getHost();
            if (host == null || host.isBlank()) {
                return null;
            }

            int port = uri.getPort() > 0 ? uri.getPort() : 5432;

            String database = uri.getPath() == null ? "" : uri.getPath();
            if (database.startsWith("/")) {
                database = database.substring(1);
            }
            if (database.isBlank()) {
                return null;
            }

            String username = null;
            String password = null;
            String userInfo = uri.getRawUserInfo();
            if (userInfo != null && !userInfo.isEmpty()) {
                String[] parts = userInfo.split(":", 2);
                username = decode(parts[0]);
                if (parts.length > 1) {
                    password = decode(parts[1]);
                }
            }

            String jdbcUrl = "jdbc:postgresql://" + host + ":" + port + "/" + database;
            if (uri.getRawQuery() != null && !uri.getRawQuery().isBlank()) {
                jdbcUrl += "?" + uri.getRawQuery();
            }

            return new ParsedUrl(jdbcUrl, username, password);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static String rawValue(ConfigurableEnvironment environment, String key) {
        // Leer del entorno del sistema evita que Spring intente resolver
        // placeholders tipo ${{...}} en el valor y falle al arrancar.
        Object value = environment.getSystemEnvironment().get(key);
        if (value != null) {
            return String.valueOf(value);
        }
        try {
            return environment.getProperty(key);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    @Override
    public int getOrder() {
        // Ejecutar despues de que Spring cargue application*.yml y el entorno.
        return Ordered.LOWEST_PRECEDENCE;
    }

    private record ParsedUrl(String jdbcUrl, String username, String password) {
    }
}
