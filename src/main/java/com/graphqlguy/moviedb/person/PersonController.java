package com.graphqlguy.moviedb.person;

import com.graphqlguy.moviedb.movie.Movie;
import com.graphqlguy.moviedb.movie.MovieCast;
import com.graphqlguy.moviedb.movie.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;
    private final MovieService movieService;

    @QueryMapping
    Person person(@Argument Long id) {
        return personService.findById(id);
    }

    @QueryMapping
    PersonPage people(@Argument int page, @Argument int size) {
        return personService.findAll(page, size);
    }

    @SchemaMapping
    List<Person> directors(Movie movie) {
        return movieService.getDirectors(movie);
    }

    @SchemaMapping
    List<MovieCast> cast(Movie movie) {
        return personService.findCast(movie.getId());
    }

    @SchemaMapping
    List<Movie> directedMovies(Person person) {
        return personService.findDirectedMovies(person);
    }

    @SchemaMapping
    List<MovieCast> movieCastCredits(Person person) {
        return personService.findMovieCastCredits(person.getId());
    }
}
