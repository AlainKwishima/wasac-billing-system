package com.wasac.billing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * Runs PostgreSQL schema fixes before Hibernate initializes so ddl-auto=update
 * does not fail when adding required columns to populated tables.
 */
@Configuration
@AutoConfigureBefore(HibernateJpaAutoConfiguration.class)
public class DatabaseMigrationAutoConfiguration {

    @Bean
    public DataSourceSchemaMigrationMarker dataSourceSchemaMigrationMarker(
            DataSource dataSource,
            @Value("${spring.datasource.url:}") String datasourceUrl) {
        if (datasourceUrl.contains("postgresql")) {
            DatabaseSchemaMigration.migrate(new JdbcTemplate(dataSource));
        }
        return new DataSourceSchemaMigrationMarker();
    }

    static final class DataSourceSchemaMigrationMarker {}
}
