package com.graphqlguy.moviedb.movie;

import com.graphqlguy.moviedb.shared.Genre;
import org.springframework.graphql.data.ArgumentValue;

/**
 * A partial update. Every movie needs a title, a year and a genre, so null leaves those
 * unchanged. The other fields may be cleared, and ArgumentValue tells a null from an
 * omitted field.
 */
public record UpdateMovieInput(
        Long id,
        String title,
        Integer releaseYear,
        Genre genre,
        ArgumentValue<Double> rating,
        ArgumentValue<Integer> runtime,
        ArgumentValue<String> plot,
        ArgumentValue<String> posterUrl,
        ArgumentValue<Integer> tmdbId) {
}
