package com.graphqlguy.moviedb;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.autoconfigure.GraphQlSourceBuilderCustomizer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.graphql.execution.SchemaReport;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SchemaTest {

    @Autowired
    AtomicReference<SchemaReport> report;

    @Test
    void schema_everyField_shouldHaveJavaBehindIt() {
        assertThat(report.get().unmappedFields()).isEmpty();
        assertThat(report.get().unmappedRegistrations()).isEmpty();
        assertThat(report.get().unmappedArguments()).isEmpty();
    }

    @TestConfiguration
    static class ReportConfig {

        @Bean
        AtomicReference<SchemaReport> schemaReport() {
            return new AtomicReference<>();
        }

        @Bean
        GraphQlSourceBuilderCustomizer captureReport(AtomicReference<SchemaReport> report) {
            return builder -> builder.inspectSchemaMappings(report::set);
        }
    }
}
