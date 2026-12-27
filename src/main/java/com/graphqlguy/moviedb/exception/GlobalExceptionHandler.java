package com.graphqlguy.moviedb.exception;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @GraphQlExceptionHandler
    GraphQLError handleNotFound(EntityNotFoundException ex, GraphqlErrorBuilder<?> error) {
        return error.errorType(ErrorType.NOT_FOUND)
                .message(ex.getMessage())
                .extensions(Map.of("entityType", ex.getEntityType()))
                .build();
    }

    @GraphQlExceptionHandler
    GraphQLError handleInvalidInput(InvalidInputException ex, GraphqlErrorBuilder<?> error) {
        return error.errorType(ErrorType.BAD_REQUEST)
                .message(ex.getMessage())
                .extensions(Map.of("field", ex.getField()))
                .build();
    }

    @GraphQlExceptionHandler
    GraphQLError handleDuplicateReview(DuplicateReviewException ex, GraphqlErrorBuilder<?> error) {
        return error.errorType(ErrorType.BAD_REQUEST)
                .message(ex.getMessage())
                .build();
    }
}
