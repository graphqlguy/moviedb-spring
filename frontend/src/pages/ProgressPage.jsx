import { useCaps } from '../context/CapabilitiesContext';
import { PROGRESS, countFeatures } from '../graphql/progress';

export default function ProgressPage() {
  const { caps } = useCaps();
  const { built, total } = countFeatures(caps);

  return (
    <div className="max-w-3xl mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold text-white mb-2">What the API can do</h1>
      <p className="text-zinc-400 mb-6">
        {built} of {total} features found in the schema. This page asks the API through introspection.
      </p>
      <div className="h-2 bg-zinc-800 rounded-full overflow-hidden mb-8">
        <div className="h-full bg-yellow-500 transition-all" style={{ width: `${(built / total) * 100}%` }} />
      </div>
      <div className="space-y-6">
        {PROGRESS.map(entry => (
          <section key={entry.number}>
            <h2 className="text-white font-semibold mb-2">Class {entry.number}: {entry.title}</h2>
            <ul className="space-y-1">
              {entry.features.map(([label, isBuilt]) => {
                const live = isBuilt(caps);
                return (
                  <li key={label} className={`text-sm flex gap-2 ${live ? 'text-teal-300' : 'text-zinc-500'}`}>
                    <span aria-hidden="true">{live ? '●' : '○'}</span>
                    <span>{label}</span>
                    <span className="sr-only">{live ? '(live)' : '(not built yet)'}</span>
                  </li>
                );
              })}
            </ul>
          </section>
        ))}
      </div>
    </div>
  );
}
