package com.graphqlguy.moviedb.config;

import graphql.scalars.ExtendedScalars;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;

@Configuration
public class GraphQlConfig {

    @Bean
    RuntimeWiringConfigurer runtimeWiring() {
        return wiring -> wiring
                .directive("range", new RangeDirective())
                .scalar(ExtendedScalars.CountryCode)
                .scalar(ExtendedScalars.DateTime);
    }
}
