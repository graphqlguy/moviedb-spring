package com.graphqlguy.moviedb.review;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;

/** Hands every committed review to the subscriptions that are open at that moment. */
@Component
public class ReviewPublisher {

    private final Sinks.Many<Review> sink = Sinks.many().multicast().directBestEffort();

    // Runs after the commit, so nobody hears about a review that was rolled back
    @TransactionalEventListener
    void onReviewCreated(ReviewCreatedEvent event) {
        // Two requests may emit at the same moment; the second one retries for up to a second
        sink.emitNext(event.review(), Sinks.EmitFailureHandler.busyLooping(Duration.ofSeconds(1)));
    }

    public Flux<Review> reviews() {
        return sink.asFlux();
    }
}
