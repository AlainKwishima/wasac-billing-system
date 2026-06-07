package com.wasac.billing.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Installs PostgreSQL triggers for bill-generation and full-payment notifications.
 */
@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class DatabaseRoutineMigration implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Override
    public void run(String... args) {
        if (!datasourceUrl.contains("postgresql")) {
            log.info("Skipping PostgreSQL billing routines (non-PostgreSQL datasource)");
            return;
        }
        installBillNotificationTrigger();
        installPaymentNotificationTrigger();
        log.info("PostgreSQL billing notification routines installed");
    }

    private void installBillNotificationTrigger() {
        jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_bill_generated_notify ON bills");
        jdbcTemplate.execute("DROP FUNCTION IF EXISTS notify_on_bill_generated()");

        jdbcTemplate.execute("""
                CREATE OR REPLACE FUNCTION notify_on_bill_generated()
                RETURNS TRIGGER AS $$
                DECLARE
                    v_user_id BIGINT;
                    v_customer_name VARCHAR(255);
                    v_period TEXT;
                    v_amount NUMERIC(14,2);
                BEGIN
                    IF NEW.approval_status = 'APPROVED'
                       AND (TG_OP = 'INSERT' OR OLD.approval_status IS DISTINCT FROM 'APPROVED') THEN
                        SELECT c.user_id, c.full_name
                        INTO v_user_id, v_customer_name
                        FROM customers c
                        WHERE c.id = NEW.customer_id;

                        IF v_user_id IS NULL THEN
                            RETURN NEW;
                        END IF;

                        v_period := TO_CHAR(TO_DATE(NEW.billing_year || '-' || NEW.billing_month || '-01', 'YYYY-MM-DD'), 'Month YYYY');
                        v_amount := NEW.total_amount;

                        INSERT INTO notifications (user_id, title, message, type, read, reference_type, reference_id, created_at)
                        VALUES (
                            v_user_id,
                            'Utility bill generated',
                            'Dear ' || v_customer_name || ', Your ' || TRIM(v_period) || ' utility bill of ' || v_amount || ' FRW has been successfully processed.',
                            'BILL_GENERATED',
                            false,
                            'BILL',
                            NEW.id,
                            NOW()
                        );
                    END IF;
                    RETURN NEW;
                END;
                $$ LANGUAGE plpgsql
                """);

        jdbcTemplate.execute("""
                CREATE TRIGGER trg_bill_generated_notify
                AFTER INSERT OR UPDATE OF approval_status ON bills
                FOR EACH ROW
                EXECUTE FUNCTION notify_on_bill_generated()
                """);
    }

    private void installPaymentNotificationTrigger() {
        jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_bill_paid_notify ON bills");
        jdbcTemplate.execute("DROP FUNCTION IF EXISTS notify_on_bill_paid()");

        jdbcTemplate.execute("""
                CREATE OR REPLACE FUNCTION notify_on_bill_paid()
                RETURNS TRIGGER AS $$
                DECLARE
                    v_user_id BIGINT;
                    v_customer_name VARCHAR(255);
                    v_period TEXT;
                    v_amount NUMERIC(14,2);
                BEGIN
                    IF NEW.status = 'PAID' AND (OLD.status IS DISTINCT FROM 'PAID') THEN
                        SELECT c.user_id, c.full_name
                        INTO v_user_id, v_customer_name
                        FROM customers c
                        WHERE c.id = NEW.customer_id;

                        IF v_user_id IS NULL THEN
                            RETURN NEW;
                        END IF;

                        v_period := TO_CHAR(TO_DATE(NEW.billing_year || '-' || NEW.billing_month || '-01', 'YYYY-MM-DD'), 'Month YYYY');
                        v_amount := NEW.total_amount;

                        INSERT INTO notifications (user_id, title, message, type, read, reference_type, reference_id, created_at)
                        VALUES (
                            v_user_id,
                            'Payment received',
                            'Dear ' || v_customer_name || ', Your ' || TRIM(v_period) || ' utility bill of ' || v_amount || ' FRW has been successfully processed.',
                            'PAYMENT_RECEIVED',
                            false,
                            'BILL',
                            NEW.id,
                            NOW()
                        );
                    END IF;
                    RETURN NEW;
                END;
                $$ LANGUAGE plpgsql
                """);

        jdbcTemplate.execute("""
                CREATE TRIGGER trg_bill_paid_notify
                AFTER UPDATE ON bills
                FOR EACH ROW
                EXECUTE FUNCTION notify_on_bill_paid()
                """);
    }
}
