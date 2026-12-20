import type { ReactNode } from 'react';
import { Link } from 'react-router';
import type { Resource } from '../hooks/useResource';

export function Loading({ label = 'Chargement…' }: { label?: string }) {
  return (
    <p className="state state-loading" role="status">
      {label}
    </p>
  );
}

export function EmptyState({ children }: { children: ReactNode }) {
  return <div className="state state-empty">{children}</div>;
}

export function ErrorNotice({ message, onRetry }: { message: string; onRetry?: () => void }) {
  return (
    <div className="notice notice-error" role="alert">
      <p>{message}</p>
      {onRetry && (
        <button type="button" className="button button-small" onClick={onRetry}>
          Réessayer
        </button>
      )}
    </div>
  );
}

export function SuccessNotice({ children }: { children: ReactNode }) {
  return (
    <div className="notice notice-success" role="status">
      <p>{children}</p>
    </div>
  );
}

export function NotFound() {
  return (
    <section className="not-found" aria-labelledby="not-found-title">
      <h1 id="not-found-title">Page introuvable</h1>
      <p>La page demandée n'existe pas ou n'est plus disponible.</p>
      <Link to="/applications" className="button">
        Retour aux candidatures
      </Link>
    </section>
  );
}

interface ResourceGateProps<T> {
  resource: Resource<T>;
  children: (data: T) => ReactNode;
}

export function ResourceGate<T>({ resource, children }: ResourceGateProps<T>) {
  if (resource.error) {
    if (resource.error.isNotFound) return <NotFound />;
    return <ErrorNotice message={resource.error.message} onRetry={resource.reload} />;
  }
  if (resource.data === undefined) return <Loading />;
  return <div aria-busy={resource.loading}>{children(resource.data)}</div>;
}
