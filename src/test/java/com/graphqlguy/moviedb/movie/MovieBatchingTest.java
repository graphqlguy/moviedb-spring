package com.graphqlguy.moviedb.movie;

import com.graphqlguy.moviedb.person.PersonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@AutoConfigureGraphQlTester
class MovieBatchingTest {

    @Autowired
    GraphQlTester tester;

    @MockitoSpyBean
    PersonService personService;

    @Test
    void directors_tenMovies_shouldLoadInOneCall() {
        tester.document("query Directors { movies(size: 10) { content { directors { name } } } }")
                .execute()
                .path("movies.content").entityList(Object.class).hasSize(10);

        verify(personService, times(1)).findDirectorsByMovieIds(argThat(ids -> ids.size() == 10));
    }
}
