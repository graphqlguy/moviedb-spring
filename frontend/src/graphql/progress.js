// One entry per class of the course: the features that class adds to the API, and how to
// recognise them in the introspected schema. ProgressPage renders this list.
export const PROGRESS = [
  { number: 1, title: 'Your first GraphQL service', features: [
    ['List movies', c => c.query('moviesAll') || c.query('movies')],
    ['Open one movie', c => c.query('movie')],
  ] },
  { number: 2, title: 'Arguments, inputs and schema evolution', features: [
    ['Filter, sort and page the movies', c => c.arg('query', 'movies', 'filter')],
    ['Browse people', c => c.query('people')],
    ['Open one person', c => c.query('person')],
  ] },
  { number: 3, title: 'Relationships', features: [
    ['Directors on a movie', c => c.field('Movie', 'directors')],
    ['Directed movies on a person', c => c.field('Person', 'directedMovies')],
    ['Cast on a movie', c => c.field('Movie', 'cast')],
    ['Acting credits on a person', c => c.field('Person', 'movieCastCredits')],
  ] },
  { number: 5, title: 'Mutations', features: [
    ['Add a movie', c => c.mutation('createMovie')],
    ['Edit a movie', c => c.mutation('updateMovie')],
    ['Delete a movie', c => c.mutation('deleteMovie')],
    ['Edit and delete people', c => c.mutation('updatePerson') && c.mutation('deletePerson')],
  ] },
  { number: 8, title: 'Authentication', features: [
    ['Sign in', c => c.mutation('login')],
    ['Register', c => c.mutation('register')],
  ] },
  { number: 9, title: 'Unions, interfaces and scalars', features: [
    ['TV shows', c => c.query('tvShows')],
    ['Search across types', c => c.query('search')],
    ["A person's TV work", c => c.field('Person', 'createdShows')],
  ] },
  { number: 10, title: 'Reviews and authorization', features: [
    ['Reviews on movies and shows', c => c.field('Movie', 'reviews') && c.field('TvShow', 'reviews')],
    ['Write and delete reviews', c => c.mutation('createReview') && c.mutation('deleteReview')],
    ['Personal watch list', c => c.query('watchlist')],
  ] },
  { number: 11, title: 'Subscriptions', features: [
    ['Live review notifications', c => c.subscription('reviewAdded')],
  ] },
  { number: 12, title: 'Cursor pagination', features: [
    ['Latest reviews feed', c => c.query('latestReviews')],
  ] },
  { number: 13, title: 'External APIs', features: [
    ['Country flags on people', c => c.field('Person', 'country')],
    ['Community ratings from TMDB', c => c.field('Movie', 'communityRating')],
  ] },
];

export function countFeatures(caps) {
  const checks = PROGRESS.flatMap(entry => entry.features.map(([, isBuilt]) => isBuilt));
  return { built: caps ? checks.filter(isBuilt => isBuilt(caps)).length : 0, total: checks.length };
}
