package com.graphqlguy.moviedb.exception;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolationException;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.util.List;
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

    @GraphQlExceptionHandler
    List<GraphQLError> handleConstraintViolations(ConstraintViolationException ex, DataFetchingEnvironment env) {
        return ex.getConstraintViolations().stream()
                .map(violation -> {
                    String path = violation.getPropertyPath().toString();
                    // "createMovie.input.title" becomes "input.title", the path the client knows
                    String field = path.substring(path.indexOf('.') + 1);
                    return GraphqlErrorBuilder.newError(env)
                            .errorType(ErrorType.BAD_REQUEST)
                            .message(field + " " + violation.getMessage())
                            .extensions(Map.of("field", field))
                            .build();
                })
                .toList();
    }
}
