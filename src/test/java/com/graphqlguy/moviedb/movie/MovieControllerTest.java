package com.graphqlguy.moviedb.movie;

import com.graphqlguy.moviedb.config.GraphQlConfig;
import com.graphqlguy.moviedb.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.GraphQlTest;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

@GraphQlTest(MovieController.class)
@Import(GraphQlConfig.class)
class MovieControllerTest {

    @Autowired
    GraphQlTester tester;

    @MockitoBean
    MovieService movieService;

    @Test
    void movie_existingId_shouldReturnSelectedFields() {
        given(movieService.findById(1L))
                .willReturn(Movie.builder().id(1L).title("Heat").rating(8.3).build());

        tester.documentName("movieCard").variable("id", 1)
                .execute()
                .path("movie.title").entity(String.class).isEqualTo("Heat")
                .path("movie.rating").entity(Double.class).isEqualTo(8.3);
    }

    @Test
    void movie_unknownId_shouldReturnNullAndNotFoundError() {
        given(movieService.findById(999L)).willThrow(new EntityNotFoundException("Movie", 999L));

        tester.documentName("movieCard").variable("id", 999)
                .execute()
                .errors().satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(error -> assertThat(error.getErrorType()).isEqualTo(ErrorType.NOT_FOUND)))
                .path("movie").valueIsNull();
    }

    @Test
    void movies_sizeAboveMaximum_shouldFailBeforeReachingTheService() {
        tester.document("query TooMany { movies(size: 101) { size } }")
                .execute()
                .errors().satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(error -> assertThat(error.getMessage())
                                .isEqualTo("size must be between 1 and 100")));

        verifyNoInteractions(movieService);
    }

    @Test
    void createMovie_blankTitle_shouldNameTheInvalidField() {
        tester.document("""
                        mutation Blank {
                          createMovie(input: { title: " ", releaseYear: 1995, genre: CRIME }) { id }
                        }""")
                .execute()
                .errors().satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(error -> assertThat(error.getExtensions())
                                .containsEntry("field", "input.title")));
    }
}
