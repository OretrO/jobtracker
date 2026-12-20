import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { getFollowUpCount } from '../api';

interface FollowUpCountValue {
  count: number | null;
  refresh: () => void;
}

const FollowUpCountContext = createContext<FollowUpCountValue>({ count: null, refresh: () => {} });

export function FollowUpCountProvider({ children }: { children: ReactNode }) {
  const [count, setCount] = useState<number | null>(null);

  const refresh = useCallback(() => {
    getFollowUpCount().then(
      (result) => setCount(result.count),
      () => setCount(null),
    );
  }, []);

  useEffect(refresh, [refresh]);

  const value = useMemo(() => ({ count, refresh }), [count, refresh]);
  return <FollowUpCountContext.Provider value={value}>{children}</FollowUpCountContext.Provider>;
}

export function useFollowUpCount(): FollowUpCountValue {
  return useContext(FollowUpCountContext);
}
