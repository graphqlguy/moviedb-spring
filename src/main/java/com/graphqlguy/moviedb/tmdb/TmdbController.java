package com.graphqlguy.moviedb.tmdb;

import com.graphqlguy.moviedb.movie.Movie;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class TmdbController {

    private final TmdbService tmdbService;

    @BatchMapping
    Map<Movie, CommunityRating> communityRating(List<Movie> movies) {
        Map<Integer, CommunityRating> ratings = tmdbService.fetchMovieRatings(
                movies.stream().map(Movie::getTmdbId).filter(Objects::nonNull).distinct().toList());
        Map<Movie, CommunityRating> ratingByMovie = new HashMap<>();
        for (Movie movie : movies) {
            // A movie without an entry in the map resolves to null
            if (ratings.containsKey(movie.getTmdbId())) {
                ratingByMovie.put(movie, ratings.get(movie.getTmdbId()));
            }
        }
        return ratingByMovie;
    }

    @QueryMapping
    @PreAuthorize("hasRole('ADMIN')")
    List<TmdbResult> tmdbSearch(@Argument String title) {
        return tmdbService.search(title);
    }
}
