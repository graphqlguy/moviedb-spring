package com.graphqlguy.moviedb.review;

import com.graphqlguy.moviedb.config.LatencySimulator;
import com.graphqlguy.moviedb.exception.DuplicateReviewException;
import com.graphqlguy.moviedb.exception.EntityNotFoundException;
import com.graphqlguy.moviedb.movie.Movie;
import com.graphqlguy.moviedb.movie.MovieRepository;
import com.graphqlguy.moviedb.tvshow.TvShow;
import com.graphqlguy.moviedb.tvshow.TvShowRepository;
import com.graphqlguy.moviedb.user.AppUser;
import com.graphqlguy.moviedb.user.Role;
import com.graphqlguy.moviedb.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final TvShowRepository tvShowRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher events;
    private final LatencySimulator latencySimulator;

    @Transactional
    public Review createReview(CreateReviewInput input, String username) {
        latencySimulator.pause();
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("No user record found for: " + username));

        Review.ReviewBuilder review = Review.builder()
                .user(user)
                .score(input.score())
                .comment(input.comment());

        // Exactly one of movieId/tvShowId is expected to be set
        if (input.subject().movieId() != null) {
            Long movieId = input.subject().movieId();
            Movie movie = movieRepository.findById(movieId)
                    .orElseThrow(() -> new EntityNotFoundException("Movie", movieId));
            if (reviewRepository.existsByMovieIdAndUserId(movieId, user.getId())) {
                throw new DuplicateReviewException();
            }
            review.movie(movie);
        } else {
            Long tvShowId = input.subject().tvShowId();
            TvShow tvShow = tvShowRepository.findById(tvShowId)
                    .orElseThrow(() -> new EntityNotFoundException("TvShow", tvShowId));
            if (reviewRepository.existsByTvShowIdAndUserId(tvShowId, user.getId())) {
                throw new DuplicateReviewException();
            }
            review.tvShow(tvShow);
        }

        Review saved;
        try {
            saved = reviewRepository.save(review.build());
        } catch (DataIntegrityViolationException e) {
            // Two concurrent createReview calls can both pass the existsBy pre-check
            // above; the unique constraint on the reviews table catches the loser here.
            throw new DuplicateReviewException();
        }
        events.publishEvent(new ReviewCreatedEvent(saved));
        return saved;
    }

    /** Only the author of a review, or an administrator, may delete it. */
    @Transactional
    public DeleteReviewResponse deleteReview(Long reviewId, String username) {
        latencySimulator.pause();
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Review", reviewId));
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("No user record found for: " + username));

        boolean isAuthor = review.getUser().getId().equals(user.getId());
        if (!isAuthor && user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("You can only delete your own reviews");
        }
        reviewRepository.delete(review);
        return new DeleteReviewResponse(true, reviewId);
    }

    public Map<Long, List<Review>> findByMovieIds(List<Long> movieIds) {
        latencySimulator.pause();
        return reviewRepository.findWithUserByMovieIdIn(movieIds).stream()
                .collect(Collectors.groupingBy(review -> review.getMovie().getId()));
    }

    public Map<Long, List<Review>> findByTvShowIds(List<Long> tvShowIds) {
        latencySimulator.pause();
        return reviewRepository.findWithUserByTvShowIdIn(tvShowIds).stream()
                .collect(Collectors.groupingBy(review -> review.getTvShow().getId()));
    }

    public Map<Long, Integer> countByMovieIds(List<Long> movieIds) {
        latencySimulator.pause();
        return reviewRepository.countByMovieIdIn(movieIds).stream()
                .collect(Collectors.toMap(MovieReviewCount::movieId, row -> Math.toIntExact(row.count())));
    }

    /** Newest first. The id makes the order unique when two reviews share a timestamp. */
    public Window<Review> findLatest(ScrollPosition position, int count) {
        latencySimulator.pause();
        return reviewRepository.findBy(position, Limit.of(count),
                Sort.by("createdAt").descending().and(Sort.by("id").descending()));
    }
}
