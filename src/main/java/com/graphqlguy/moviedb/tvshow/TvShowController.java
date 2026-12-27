package com.graphqlguy.moviedb.tvshow;

import com.graphqlguy.moviedb.person.Person;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class TvShowController {

    private final TvShowService tvShowService;

    @QueryMapping
    TvShow tvShow(@Argument Long id) {
        return tvShowService.findById(id);
    }

    @QueryMapping
    TvShowPage tvShows(@Argument int page, @Argument int size) {
        return tvShowService.findAll(page, size);
    }

    @BatchMapping
    List<Set<Person>> creators(List<TvShow> shows) {
        Map<Long, Set<Person>> creatorsByShowId = tvShowService.findCreatorsByShowIds(ids(shows));
        return shows.stream()
                .map(show -> creatorsByShowId.getOrDefault(show.getId(), Set.of()))
                .toList();
    }

    @BatchMapping
    List<List<TvShowCast>> cast(List<TvShow> shows) {
        Map<Long, List<TvShowCast>> castByShowId = tvShowService.findCastByShowIds(ids(shows));
        return shows.stream()
                .map(show -> castByShowId.getOrDefault(show.getId(), List.of()))
                .toList();
    }

    @BatchMapping
    List<List<Episode>> episodes(List<TvShow> shows) {
        Map<Long, List<Episode>> episodesByShowId = tvShowService.findEpisodesByShowIds(ids(shows));
        return shows.stream()
                .map(show -> episodesByShowId.getOrDefault(show.getId(), List.of()))
                .toList();
    }

    private static Set<Long> ids(List<TvShow> shows) {
        return shows.stream().map(TvShow::getId).collect(Collectors.toSet());
    }
}
