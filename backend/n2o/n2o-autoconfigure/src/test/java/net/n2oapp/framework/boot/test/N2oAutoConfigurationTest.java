package net.n2oapp.framework.boot.test;

import net.n2oapp.framework.boot.N2oMessagesConfiguration;
import net.n2oapp.framework.boot.N2oSqlAutoConfiguration;
import net.n2oapp.framework.boot.sql.SqlDataProviderEngine;
import net.n2oapp.framework.boot.sql.rowmapper.PostgresIndexRowMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class N2oAutoConfigurationTest {

    @ParameterizedTest
    @CsvSource({"250ms, 250", "2m, 120000", "60, 60000", "0, 0"})
    void messageCacheDuration(String duration, long expectedMillis) {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(N2oMessagesConfiguration.class))
                .withPropertyValues("spring.messages.cache-duration=" + duration)
                .run(ctx -> assertThat(ctx.getBean("n2oMessageSource"))
                        .hasFieldOrPropertyWithValue("cacheMillis", expectedMillis));
    }

    @Test
    void sql() {
        new ApplicationContextRunner()
                .withPropertyValues("spring.datasource.driver-class-name=org.h2.Driver",
                        "spring.datasource.url=jdbc:h2:mem:test",
                        "spring.datasource.username=sa",
                        "spring.datasource.password=sa")
//                .withClassLoader(new FilteredClassLoader(JdbcTemplate.class))
                .withConfiguration(AutoConfigurations.of(
                        DataSourceAutoConfiguration.class,
                        JdbcTemplateAutoConfiguration.class,
                        N2oSqlAutoConfiguration.class)).run(ctx -> {
            assertThat(ctx).hasSingleBean(SqlDataProviderEngine.class);
            assertThat(ctx).hasSingleBean(PostgresIndexRowMapper.class);
        });
    }
}
