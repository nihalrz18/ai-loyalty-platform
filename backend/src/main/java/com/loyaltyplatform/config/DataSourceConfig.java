package com.loyaltyplatform.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.sql.DataSource;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(DataSourceProperties.class)
public class DataSourceConfig {

    private final DataSourceProperties properties;
    private final Environment environment;

    public DataSourceConfig(DataSourceProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
    }

    @Bean
    @Primary
    public DataSource dataSource() {
        String url = properties.determineUrl();
        if (!StringUtils.hasText(url)) {
            url = environment.getProperty("DATABASE_URL");
        }

        url = normalizeJdbcUrl(url);

        if (!StringUtils.hasText(url)) {
            url = "jdbc:postgresql://localhost:5432/loyaltydb";
        }

        properties.setUrl(url);
        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    private String normalizeJdbcUrl(String url) {
        if (!StringUtils.hasText(url)) {
            return url;
        }
        if (url.startsWith("jdbc:")) {
            return url;
        }
        if (url.startsWith("postgresql://") || url.startsWith("postgres://")) {
            return "jdbc:" + url;
        }
        return url;
    }
}
