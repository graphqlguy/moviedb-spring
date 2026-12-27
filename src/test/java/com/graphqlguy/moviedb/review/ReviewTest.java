package com.graphqlguy.moviedb.review;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.server.WebGraphQlHandler;
import org.springframework.graphql.test.tester.WebGraphQlTester;
import org.springframework.security.test.context.support.WithMockUser;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ReviewTest {

    private static final String CREATE_REVIEW = """
            mutation CreateReview($movieId: ID!) {
              createReview(input: { subject: { movieId: $movieId }, score: 9 }) { id score }
            }""";

    private final WebGraphQlTester tester;

    // The handler carries the signed-in user of the test to the threads that load the data
    ReviewTest(@Autowired WebGraphQlHandler handler) {
        this.tester = WebGraphQlTester.create(handler);
    }

    @Test
    void createReview_anonymousCaller_shouldBeUnauthorized() {
        tester.document(CREATE_REVIEW).variable("movieId", 6)
                .execute()
                .errors().satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(error -> assertThat(error.getErrorType()).isEqualTo(ErrorType.UNAUTHORIZED)));
    }

    @Test
    @WithMockUser("user")
    void deleteReview_reviewOfAnotherUser_shouldBeForbidden() {
        tester.document("mutation DeleteReview { deleteReview(id: 1) { success } }")
                .execute()
                .errors().satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(error -> assertThat(error.getErrorType()).isEqualTo(ErrorType.FORBIDDEN)));
    }

    @Test
    @WithMockUser("user")
    void reviewAdded_newReview_shouldReachTheSubscriber() {
        Flux<Integer> scores = tester.document("subscription Reviews { reviewAdded(movieId: 7) { score } }")
                .executeSubscription()
                .toFlux("reviewAdded.score", Integer.class);

        StepVerifier.create(scores)
                .then(() -> tester.document(CREATE_REVIEW).variable("movieId", 7).executeAndVerify())
                .expectNext(9)
                .thenCancel()
                .verify(Duration.ofSeconds(5));
    }
}
