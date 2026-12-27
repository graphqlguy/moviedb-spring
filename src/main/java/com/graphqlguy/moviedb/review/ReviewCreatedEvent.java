package com.graphqlguy.moviedb.review;

/** Published inside the transaction that saves a review. */
public record ReviewCreatedEvent(Review review) {
}
