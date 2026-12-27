package com.graphqlguy.moviedb.country;

import com.graphqlguy.moviedb.person.Person;
import lombok.extern.slf4j.Slf4j;
import org.dataloader.DataLoader;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.execution.BatchLoaderRegistry;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Controller
public class CountryController {

    private final CountryService countryService;

    CountryController(CountryService countryService, BatchLoaderRegistry registry) {
        this.countryService = countryService;
        registry.forTypePair(String.class, Country.class)
                .registerMappedBatchLoader((codes, environment) -> Mono.fromCallable(() -> load(codes)));
    }

    @SchemaMapping
    CompletableFuture<Country> country(Person person, DataLoader<String, Country> countries) {
        String code = person.getCountryCode();
        return code == null ? CompletableFuture.completedFuture(null) : countries.load(code);
    }

    private Map<String, Country> load(Set<String> codes) {
        try {
            return countryService.findByCodes(codes);
        } catch (RuntimeException ex) {
            // The flag is optional, so a failing remote API leaves it null
            log.warn("Countries {} could not be loaded: {}", codes, ex.getMessage());
            return Map.of();
        }
    }
}
