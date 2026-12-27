package com.graphqlguy.moviedb.config;

import graphql.ExecutionInput;
import graphql.execution.preparsed.persisted.ApolloPersistedQuerySupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.graphql.autoconfigure.GraphQlSourceBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static java.nio.charset.StandardCharsets.UTF_8;

/** In production, runs only the operations stored in resources/graphql-trusted. */
@Configuration
@Profile("prod")
public class TrustedDocumentsConfig {

    @Bean
    GraphQlSourceBuilderCustomizer trustedDocuments(
            @Value("classpath:graphql-trusted/*.graphql") Resource[] files)
            throws IOException, NoSuchAlgorithmException {

        Map<String, String> documents = new HashMap<>();
        for (Resource file : files) {
            byte[] content = file.getContentAsByteArray();
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(content);
            documents.put(HexFormat.of().formatHex(hash), file.getContentAsString(UTF_8));
        }
        var provider = new TrustedDocuments(documents);
        return source -> source.configureGraphQl(graphQl -> graphQl.preparsedDocumentProvider(provider));
    }

    static class TrustedDocuments extends ApolloPersistedQuerySupport {

        TrustedDocuments(Map<String, String> documents) {
            // For an unknown id, get() returns null and GraphQL Java answers PersistedQueryNotFound
            super((id, input, parseAndValidate) ->
                    CompletableFuture.completedFuture(parseAndValidate.apply(documents.get(id))));
        }

        // The parent class runs a request without an id as it is. We treat it as an unknown document.
        @Override
        protected Optional<Object> getPersistedQueryId(ExecutionInput input) {
            return super.getPersistedQueryId(input).or(() -> Optional.of("none"));
        }
    }
}
