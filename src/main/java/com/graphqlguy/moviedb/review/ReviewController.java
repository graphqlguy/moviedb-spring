package com.graphqlguy.moviedb.review;

import com.graphqlguy.moviedb.movie.Movie;
import com.graphqlguy.moviedb.shared.Content;
import com.graphqlguy.moviedb.tvshow.TvShow;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.graphql.data.query.ScrollSubrange;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewPublisher reviewPublisher;

    @BatchMapping
    List<List<Review>> reviews(List<Movie> movies) {
        Map<Long, List<Review>> reviewsByMovieId = reviewService.findByMovieIds(
                movies.stream().map(Movie::getId).toList());
        return movies.stream()
                .map(movie -> reviewsByMovieId.getOrDefault(movie.getId(), List.of()))
                .toList();
    }

    @BatchMapping
    List<Integer> reviewCount(List<Movie> movies) {
        Map<Long, Integer> countByMovieId = reviewService.countByMovieIds(
                movies.stream().map(Movie::getId).toList());
        return movies.stream()
                .map(movie -> countByMovieId.getOrDefault(movie.getId(), 0))
                .toList();
    }

    @BatchMapping(field = "reviews")
    List<List<Review>> tvShowReviews(List<TvShow> shows) {
        Map<Long, List<Review>> reviewsByShowId = reviewService.findByTvShowIds(
                shows.stream().map(TvShow::getId).toList());
        return shows.stream()
                .map(show -> reviewsByShowId.getOrDefault(show.getId(), List.of()))
                .toList();
    }

    @QueryMapping
    Window<Review> latestReviews(ScrollSubrange subrange) {
        ScrollPosition position = subrange.position().orElse(ScrollPosition.keyset());
        return reviewService.findLatest(position, subrange.count().orElseThrow());
    }

    @SchemaMapping
    Content content(Review review) {
        return review.getMovie() != null ? review.getMovie() : review.getTvShow();
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    Review createReview(@Argument @Valid CreateReviewInput input, Principal principal) {
        return reviewService.createReview(input, principal.getName());
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    DeleteReviewResponse deleteReview(@Argument Long id, Principal principal) {
        return reviewService.deleteReview(id, principal.getName());
    }

    @SubscriptionMapping
    Flux<Review> reviewAdded(@Argument Long movieId) {
        return reviewPublisher.reviews()
                .filter(review -> movieId == null
                        || review.getMovie() != null && movieId.equals(review.getMovie().getId()));
    }
}
