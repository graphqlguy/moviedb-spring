package com.graphqlguy.moviedb.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureHttpGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.HttpGraphQlTester;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureHttpGraphQlTester
class LoginHttpTest {

    @Autowired
    HttpGraphQlTester tester;

    @Test
    void login_returnedToken_shouldAuthenticateTheNextRequest() {
        String token = tester.document("""
                        mutation Login {
                          login(input: { username: "user", password: "user123" }) { token }
                        }""")
                .execute()
                .path("login.token").entity(String.class).get();

        tester.mutate().headers(headers -> headers.setBearerAuth(token)).build()
                .document("query WatchList { watchlist { content { title } } }")
                .execute()
                .path("watchlist[0].content.title").entity(String.class).isEqualTo("The Matrix");
    }
}
