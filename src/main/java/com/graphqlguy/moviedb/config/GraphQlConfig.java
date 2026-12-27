package com.graphqlguy.moviedb.config;

import graphql.analysis.MaxQueryComplexityInstrumentation;
import graphql.scalars.ExtendedScalars;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;
import org.springframework.graphql.server.TimeoutWebGraphQlInterceptor;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Configuration
public class GraphQlConfig {

    @Bean
    RuntimeWiringConfigurer runtimeWiring() {
        return wiring -> wiring
                .directive("range", new RangeDirective())
                .scalar(ExtendedScalars.CountryCode)
                .scalar(ExtendedScalars.DateTime);
    }

    /** Gives up on a request that runs for too long and answers with 408 Request Timeout. */
    @Bean
    TimeoutWebGraphQlInterceptor requestTimeout() {
        return new TimeoutWebGraphQlInterceptor(Duration.ofSeconds(10));
    }

    /** Counts the fields a query may return, so a page of 100 costs ten times a page of 10. */
    @Bean
    MaxQueryComplexityInstrumentation queryComplexity() {
        return new MaxQueryComplexityInstrumentation(5_000, (field, childComplexity) -> {
            Map<String, Object> arguments = field.getArguments();
            int items = 1;
            if (arguments.get("size") instanceof Integer size) {
                items = size;
            } else if (arguments.get("first") instanceof Integer first) {
                items = first;
            } else if (arguments.get("ids") instanceof List<?> ids) {
                items = ids.size();
            }
            // @range runs later, so a negative or huge number can still arrive here
            return 1 + Math.clamp(items, 1, 100) * childComplexity;
        });
    }
}
