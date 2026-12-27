# Movie Database: Spring for GraphQL

The companion project of our [Spring GraphQL course](https://graphqlguy.com/docs/tutorial-SpringGraphQL/your-first-graphql-service).

The `main` branch holds a complete Spring Boot backend and a React frontend, without an API between them. The course adds the GraphQL API step by step. The frontend asks the API what it supports, and shows each page as soon as its operations exist.

## Run it

You need Java 21 or later and Node.js 22 or later.

```bash
./mvnw spring-boot:run
```

In a second terminal:

```bash
cd frontend
npm install
npm run dev
```

| Address | What it is |
|---|---|
| http://localhost:5173 | the frontend |
| http://localhost:8080/graphql | the GraphQL endpoint, from Class 1 on |
| http://localhost:8080/graphiql | a query editor, from Class 1 on |

The database is in memory. Every start loads the same movies, shows, people and reviews.

## Branches

`main` is the starting point. `class_1` to `class_15` hold the finished code of each class, so Class 5 starts from `class_4`.

| Class | Topic |
|---|---|
| 1 | Your first GraphQL service |
| 2 | Arguments, inputs and schema evolution |
| 3 | Relationships and nested fields |
| 4 | The N+1 problem and `@BatchMapping` |
| 5 | Mutations |
| 6 | Error handling |
| 7 | Input validation and directives |
| 8 | Authentication |
| 9 | Interfaces, unions and custom scalars |
| 10 | Reviews and authorization |
| 11 | Subscriptions |
| 12 | Cursor pagination |
| 13 | Fields from remote APIs |
| 14 | Ready for production |
| 15 | Testing |

## Accounts

| Username | Password | Role |
|---|---|---|
| `user` | `user123` | user |
| `admin` | `admin123` | administrator |

These accounts and the signing key in `application.yaml` are for local use only.

## Options

- `./mvnw spring-boot:run -Dspring-boot.run.profiles=slow` adds one second to every service call and prints the SQL. Classes 3 and 4 use it to show the N+1 problem.
- `TMDB_API_KEY` is an environment variable with an API read access token from [TMDB](https://www.themoviedb.org/settings/api). With it, Class 13 shows community ratings. Everything else works without it.
- `./mvnw clean verify` runs the tests.
