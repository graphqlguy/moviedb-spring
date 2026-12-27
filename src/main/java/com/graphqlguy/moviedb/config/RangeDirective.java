package com.graphqlguy.moviedb.config;

import com.graphqlguy.moviedb.exception.InvalidInputException;
import graphql.schema.DataFetcher;
import graphql.schema.GraphQLAppliedDirective;
import graphql.schema.GraphQLArgument;
import graphql.schema.idl.SchemaDirectiveWiring;
import graphql.schema.idl.SchemaDirectiveWiringEnvironment;

/** Checks every argument marked with {@code @range} before the field's own data fetcher runs. */
public class RangeDirective implements SchemaDirectiveWiring {

    @Override
    public GraphQLArgument onArgument(SchemaDirectiveWiringEnvironment<GraphQLArgument> environment) {
        String name = environment.getElement().getName();
        GraphQLAppliedDirective range = environment.getAppliedDirective();
        int min = range.getArgument("min").getValue();
        int max = range.getArgument("max").getValue();

        DataFetcher<?> next = environment.getFieldDataFetcher();
        environment.setFieldDataFetcher(env -> {
            Integer value = env.getArgument(name);
            if (value != null && (value < min || value > max)) {
                throw new InvalidInputException(name, name + " must be between " + min + " and " + max);
            }
            return next.get(env);
        });
        return environment.getElement();
    }
}
