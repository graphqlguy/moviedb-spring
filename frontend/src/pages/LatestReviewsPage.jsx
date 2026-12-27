import { Link } from 'react-router-dom';
import { useQuery } from '@apollo/client/react';
import { useCaps } from '../context/CapabilitiesContext';
import { NOOP } from '../graphql/documents';
import FeaturePending from '../components/FeaturePending';

const PAGE_SIZE = 3;

export default function LatestReviewsPage() {
  const { docs } = useCaps();
  const { data, loading, error, fetchMore } = useQuery(docs.LATEST_REVIEWS ?? NOOP, {
    variables: { first: PAGE_SIZE },
    skip: !docs.LATEST_REVIEWS,
    fetchPolicy: 'cache-and-network',
  });

  if (!docs.LATEST_REVIEWS) return (
    <FeaturePending
      title="No review feed yet"
      hint="Add a latestReviews connection to the schema to page through reviews with a cursor."
    />
  );

  const connection = data?.latestReviews;
  const edges = connection?.edges ?? [];

  const loadMore = () => fetchMore({
    variables: { first: PAGE_SIZE, after: connection.pageInfo.endCursor },
    updateQuery: (previous, { fetchMoreResult }) => ({
      latestReviews: {
        ...fetchMoreResult.latestReviews,
        edges: [...previous.latestReviews.edges, ...fetchMoreResult.latestReviews.edges],
      },
    }),
  });

  return (
    <div className="max-w-3xl mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold text-white mb-6">Latest reviews</h1>
      {error && <p className="text-red-400">Error: {error.message}</p>}
      <div className="space-y-4">
        {edges.map(({ cursor, node }) => (
          <article key={cursor} className="bg-zinc-900 border border-zinc-800 rounded-xl p-4">
            <div className="flex justify-between gap-4">
              <Link
                to={node.content.__typename === 'TvShow' ? `/tvshow/${node.content.id}` : `/movie/${node.content.id}`}
                className="text-white font-medium hover:text-yellow-400"
              >
                {node.content.title}
              </Link>
              <span className="text-white text-sm"><span className="text-yellow-400">★</span> {node.score}/10</span>
            </div>
            {node.comment && <p className="text-zinc-300 text-sm mt-2">{node.comment}</p>}
            <p className="text-zinc-500 text-xs mt-2">
              {node.user.username}, {new Date(node.createdAt).toLocaleDateString()}
            </p>
          </article>
        ))}
      </div>
      {loading && <p className="text-zinc-500 mt-6">Loading reviews...</p>}
      {connection?.pageInfo.hasNextPage && (
        <button
          onClick={loadMore}
          className="mt-6 bg-yellow-500 hover:bg-yellow-400 text-black font-semibold px-5 py-2 rounded-lg text-sm transition-colors"
        >
          Load more
        </button>
      )}
    </div>
  );
}
