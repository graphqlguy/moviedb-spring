package com.graphqlguy.moviedb.person;

import com.graphqlguy.moviedb.movie.Movie;
import com.graphqlguy.moviedb.movie.MovieCast;
import com.graphqlguy.moviedb.tvshow.TvShow;
import com.graphqlguy.moviedb.tvshow.TvShowCast;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;

    @QueryMapping
    Person person(@Argument Long id) {
        return personService.findById(id);
    }

    @QueryMapping
    PersonPage people(@Argument int page, @Argument int size) {
        return personService.findAll(page, size);
    }

    @BatchMapping
    List<List<Person>> directors(List<Movie> movies) {
        Map<Long, List<Person>> directorsByMovieId = personService.findDirectorsByMovieIds(
                movies.stream().map(Movie::getId).toList());
        return movies.stream()
                .map(movie -> directorsByMovieId.getOrDefault(movie.getId(), List.of()))
                .toList();
    }

    @BatchMapping
    List<List<MovieCast>> cast(List<Movie> movies) {
        Map<Long, List<MovieCast>> castByMovieId = personService.findCastByMovieIds(
                movies.stream().map(Movie::getId).toList());
        return movies.stream()
                .map(movie -> castByMovieId.getOrDefault(movie.getId(), List.of()))
                .toList();
    }

    @BatchMapping
    List<List<Movie>> directedMovies(List<Person> people) {
        Map<Long, List<Movie>> moviesByPersonId = personService.findDirectedMoviesByPersonIds(
                people.stream().map(Person::getId).toList());
        return people.stream()
                .map(person -> moviesByPersonId.getOrDefault(person.getId(), List.of()))
                .toList();
    }

    @BatchMapping
    List<List<MovieCast>> movieCastCredits(List<Person> people) {
        Map<Long, List<MovieCast>> creditsByPersonId = personService.findMovieCastCreditsByPersonIds(
                people.stream().map(Person::getId).toList());
        return people.stream()
                .map(person -> creditsByPersonId.getOrDefault(person.getId(), List.of()))
                .toList();
    }

    @BatchMapping
    List<List<TvShow>> createdShows(List<Person> people) {
        Map<Long, List<TvShow>> showsByPersonId = personService.findCreatedShowsByPersonIds(
                people.stream().map(Person::getId).toList());
        return people.stream()
                .map(person -> showsByPersonId.getOrDefault(person.getId(), List.of()))
                .toList();
    }

    @BatchMapping
    List<List<TvShowCast>> tvShowCastCredits(List<Person> people) {
        Map<Long, List<TvShowCast>> creditsByPersonId = personService.findTvShowCastCreditsByPersonIds(
                people.stream().map(Person::getId).toList());
        return people.stream()
                .map(person -> creditsByPersonId.getOrDefault(person.getId(), List.of()))
                .toList();
    }

    @MutationMapping
    Person createPerson(@Argument @Valid CreatePersonInput input) {
        return personService.createPerson(input);
    }

    @MutationMapping
    Person updatePerson(@Argument UpdatePersonInput input) {
        return personService.updatePerson(input);
    }

    @MutationMapping
    DeletePersonResponse deletePerson(@Argument Long id, @Argument boolean force) {
        return personService.delete(id, force);
    }
}
