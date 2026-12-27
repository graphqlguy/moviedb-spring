package com.graphqlguy.moviedb.movie;

import com.graphqlguy.moviedb.shared.Genre;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMovieInput(
        @NotBlank @Size(max = 200) String title,
        @Min(1888) @Max(2100) Integer releaseYear,
        Genre genre,
        @DecimalMin("0") @DecimalMax("10") Double rating,
        @Min(1) @Max(600) Integer runtime,
        @Size(max = 2000) String plot,
        @Size(max = 500) String posterUrl,
        Integer tmdbId) {
}
