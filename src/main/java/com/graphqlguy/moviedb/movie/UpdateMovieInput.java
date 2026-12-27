package com.graphqlguy.moviedb.movie;

import com.graphqlguy.moviedb.shared.Genre;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.graphql.data.ArgumentValue;

/**
 * A partial update. Every movie needs a title, a year and a genre, so null leaves those
 * unchanged. The other fields may be cleared, and ArgumentValue tells a null from an
 * omitted field.
 */
public record UpdateMovieInput(
        @NotNull Long id,
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 200) String title,
        @Min(1888) @Max(2100) Integer releaseYear,
        Genre genre,
        ArgumentValue<@DecimalMin("0") @DecimalMax("10") Double> rating,
        ArgumentValue<@Min(1) @Max(600) Integer> runtime,
        ArgumentValue<@Size(max = 2000) String> plot,
        ArgumentValue<@Size(max = 500) String> posterUrl,
        ArgumentValue<Integer> tmdbId) {
}
