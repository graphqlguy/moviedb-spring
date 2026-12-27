package com.graphqlguy.moviedb.movie;

import graphql.GraphqlErrorBuilder;
import graphql.execution.DataFetcherResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @QueryMapping
    List<Movie> moviesAll() {
        return movieService.findAll();
    }

    @QueryMapping
    Movie movie(@Argument Long id) {
        return movieService.findById(id);
    }

    @QueryMapping
    MoviePage movies(@Argument MovieFilter filter, @Argument int page,
                     @Argument int size, @Argument MovieSort sort) {
        return movieService.findMovies(filter, page, size, sort);
    }

    @QueryMapping
    DataFetcherResult<List<Movie>> moviesByIds(@Argument @Size(max = 50) List<Long> ids,
                                             GraphqlErrorBuilder<?> error) {
        List<Movie> found = movieService.findByIds(ids);
        List<Long> missing = new ArrayList<>(ids);
        missing.removeAll(found.stream().map(Movie::getId).toList());

        var result = DataFetcherResult.<List<Movie>>newResult().data(found);
        if (!missing.isEmpty()) {
            result.error(error.errorType(ErrorType.NOT_FOUND)
                    .message("Movies not found: " + missing)
                    .build());
        }
        return result.build();
    }

    @MutationMapping
    Movie createMovie(@Argument @Valid CreateMovieInput input) {
        return movieService.createMovie(input);
    }

    @MutationMapping
    Movie updateMovie(@Argument @Valid UpdateMovieInput input) {
        return movieService.updateMovie(input);
    }

    @MutationMapping
    DeleteMovieResponse deleteMovie(@Argument Long id) {
        return movieService.deleteMovie(id);
    }
}
