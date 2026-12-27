import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { fetchCapabilities } from '../graphql/capabilities';
import { buildDocuments } from '../graphql/documents';

const CapabilitiesContext = createContext({ status: 'loading', caps: null, docs: {}, reload: () => {} });

const POLL_INTERVAL_MS = 3000;

function toState(caps) {
  return caps.status === 'ready'
    ? { status: 'ready', caps, docs: buildDocuments(caps) }
    : { status: caps.status, caps: null, docs: {} };
}

// Introspects the backend schema and derives every GraphQL document the app may
// send. Pages consult `docs` (null = feature not built yet) and `caps`
// (fine-grained field checks). In development it asks again every few seconds, so
// a new schema field lights up its part of the page after a backend restart.
export function CapabilitiesProvider({ children }) {
  const [state, setState] = useState({ status: 'loading', caps: null, docs: {} });

  const reload = useCallback(async () => {
    setState({ status: 'loading', caps: null, docs: {} });
    setState(toState(await fetchCapabilities()));
  }, []);

  useEffect(() => {
    fetchCapabilities().then(caps => setState(toState(caps)));
    if (!import.meta.env.DEV) return;
    const timer = setInterval(async () => {
      if (document.hidden) return;
      const caps = await fetchCapabilities();
      setState(current => {
        // Keep the page while the backend restarts; replace it once the schema differs
        if (caps.status === 'backend-down' && current.status === 'ready') return current;
        const unchanged = caps.status === current.status
          && caps.signature === current.caps?.signature;
        return unchanged || current.status === 'loading' ? current : toState(caps);
      });
    }, POLL_INTERVAL_MS);
    return () => clearInterval(timer);
  }, []);

  return (
    <CapabilitiesContext.Provider value={{ ...state, reload }}>
      {children}
    </CapabilitiesContext.Provider>
  );
}

// eslint-disable-next-line react-refresh/only-export-components -- hook lives alongside its provider by design
export const useCaps = () => useContext(CapabilitiesContext);
