package com.graphqlguy.moviedb.config;

import graphql.validation.QueryComplexityLimits;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;

/** Applies the document limits to every request and returns its id in a header. */
@Component
public class RequestInterceptor implements WebGraphQlInterceptor {

    // GraphiQL and code generators send an introspection query that is 15 levels deep
    private static final QueryComplexityLimits LIMITS = QueryComplexityLimits.newLimits()
            .maxDepth(15)
            .maxFieldsCount(500)
            .build();

    @Override
    public Mono<WebGraphQlResponse> intercept(WebGraphQlRequest request, Chain chain) {
        request.configureExecutionInput((input, builder) ->
                builder.graphQLContext(Map.of(QueryComplexityLimits.KEY, LIMITS)).build());

        return chain.next(request).doOnNext(response ->
                response.getResponseHeaders().set("X-Execution-Id",
                        response.getExecutionInput().getExecutionIdNonNull().toString()));
    }
}
