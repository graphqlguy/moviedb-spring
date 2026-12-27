package com.graphqlguy.moviedb.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @MutationMapping
    AuthResponse login(@Argument LoginInput input) {
        return userService.login(input);
    }

    @MutationMapping
    AuthResponse register(@Argument @Valid RegisterInput input) {
        return userService.register(input);
    }

    @SchemaMapping(typeName = "User")
    String email(AppUser user, Authentication viewer) {
        boolean isSelf = user.getUsername().equals(viewer.getName());
        boolean isAdmin = viewer.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        return isSelf || isAdmin ? user.getEmail() : null;
    }
}
