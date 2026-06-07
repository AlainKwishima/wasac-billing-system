package com.wasac.billing.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Safe PostgreSQL schema updates for existing databases.
 * Hibernate ddl-auto=update cannot add NOT NULL columns when rows already exist.
 */
@Slf4j
public final class DatabaseSchemaMigration {

    private DatabaseSchemaMigration() {}

    public static void migrate(JdbcTemplate jdbcTemplate) {
        addBooleanColumn(jdbcTemplate, "users", "active", true);
        addBooleanColumn(jdbcTemplate, "users", "email_verified", false);
        addPhoneColumn(jdbcTemplate);

        jdbcTemplate.update(
                "UPDATE users SET email_verified = true WHERE email IN ('admin@wasac.rw', 'admin@example.com') AND email_verified = false"
        );

        log.info("PostgreSQL users table schema migration completed");
    }

    private static void addPhoneColumn(JdbcTemplate jdbcTemplate) {
        if (!columnExists(jdbcTemplate, "users", "phone")) {
            jdbcTemplate.execute("ALTER TABLE users ADD COLUMN phone varchar(20)");
            log.info("Added column users.phone");
        }

        jdbcTemplate.update("""
                UPDATE users
                SET phone = '+2507880' || LPAD(id::text, 5, '0')
                WHERE phone IS NULL OR TRIM(phone) = ''
                """);

        jdbcTemplate.update("UPDATE users SET phone = '+250788000001' WHERE email = 'admin@wasac.rw'");
        jdbcTemplate.update("UPDATE users SET phone = '+250788000002' WHERE email = 'operator@wasac.rw'");
        jdbcTemplate.update("UPDATE users SET phone = '+250788000003' WHERE email = 'finance@wasac.rw'");
        jdbcTemplate.update("UPDATE users SET phone = '+250788123456' WHERE email = 'customer@wasac.rw'");

        jdbcTemplate.execute("ALTER TABLE users ALTER COLUMN phone SET NOT NULL");
    }

    private static void addBooleanColumn(JdbcTemplate jdbcTemplate, String table, String column, boolean defaultValue) {
        if (columnExists(jdbcTemplate, table, column)) {
            jdbcTemplate.update(
                    "UPDATE " + table + " SET " + column + " = ? WHERE " + column + " IS NULL",
                    defaultValue
            );
            jdbcTemplate.execute(
                    "ALTER TABLE " + table + " ALTER COLUMN " + column + " SET DEFAULT " + defaultValue
            );
            jdbcTemplate.execute(
                    "ALTER TABLE " + table + " ALTER COLUMN " + column + " SET NOT NULL"
            );
            return;
        }

        jdbcTemplate.execute(
                "ALTER TABLE " + table
                        + " ADD COLUMN " + column
                        + " boolean NOT NULL DEFAULT " + defaultValue
        );
        log.info("Added column {}.{} with default {}", table, column, defaultValue);
    }

    private static boolean columnExists(JdbcTemplate jdbcTemplate, String table, String column) {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE table_schema = 'public'
                  AND table_name = ?
                  AND column_name = ?
                """,
                Integer.class,
                table,
                column
        );
        return count != null && count > 0;
    }
}
