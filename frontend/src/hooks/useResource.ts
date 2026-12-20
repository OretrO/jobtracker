import { useCallback, useEffect, useState, type DependencyList } from 'react';
import { toRequestError, type ApiRequestError } from '../api';

export interface Resource<T> {
  data: T | undefined;
  error: ApiRequestError | null;
  loading: boolean;
  reload: () => void;
  setData: (update: (current: T) => T) => void;
  replace: (data: T) => void;
}

interface State<T> {
  data: T | undefined;
  error: ApiRequestError | null;
  loading: boolean;
}

export function useResource<T>(load: () => Promise<T>, deps: DependencyList): Resource<T> {
  const [state, setState] = useState<State<T>>({ data: undefined, error: null, loading: true });
  const [version, setVersion] = useState(0);

  useEffect(() => {
    let active = true;
    setState((current) => ({ ...current, error: null, loading: true }));
    load().then(
      (data) => active && setState({ data, error: null, loading: false }),
      (error: unknown) => active && setState((current) => ({ ...current, error: toRequestError(error), loading: false })),
    );
    return () => {
      active = false;
    };
  }, [...deps, version]);

  const reload = useCallback(() => setVersion((v) => v + 1), []);
  const setData = useCallback((update: (current: T) => T) => {
    setState((current) => (current.data === undefined ? current : { ...current, data: update(current.data) }));
  }, []);

  const replace = useCallback((data: T) => setState({ data, error: null, loading: false }), []);

  return { ...state, reload, setData, replace };
}
