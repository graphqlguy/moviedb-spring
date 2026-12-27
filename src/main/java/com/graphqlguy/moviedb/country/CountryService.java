package com.graphqlguy.moviedb.country;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CountryService {

    private final HttpSyncGraphQlClient client;
    private final Cache<String, Country> cache = Caffeine.newBuilder()
            .maximumSize(300)
            .expireAfterWrite(Duration.ofHours(12))
            .build();

    CountryService(RestClient.Builder builder) {
        this.client = HttpSyncGraphQlClient.create(
                builder.baseUrl("https://countries.trevorblades.com/").build());
    }

    /** Asks the remote API only for the codes that the cache does not hold, in one request. */
    public Map<String, Country> findByCodes(Set<String> codes) {
        return cache.getAll(codes, this::fetch);
    }

    private Map<String, Country> fetch(Set<? extends String> codes) {
        List<Country> countries = client.documentName("countriesByCode")
                .variable("codes", codes)
                .retrieveSync("countries")
                .toEntityList(Country.class);
        return countries.stream().collect(Collectors.toMap(Country::code, Function.identity()));
    }
}
