import { Link, useSearchParams } from 'react-router';
import { getOptions, listApplications } from '../../api';
import { ApplicationTable } from '../../components/ApplicationTable';
import { EmptyState, ResourceGate } from '../../components/States';
import { useResource } from '../../hooks/useResource';

export function ApplicationListPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const status = searchParams.get('status') ?? '';
  const options = useResource(getOptions, []);
  const applications = useResource(() => listApplications(status || undefined), [status]);
  const statuses = options.data?.statuses ?? [];
  const knownStatus = statuses.some((s) => s.code === status) ? status : '';

  function handleStatusChange(value: string) {
    setSearchParams(value ? { status: value } : {}, { replace: true });
  }

  return (
    <>
      <div className="page-header">
        <h1>Candidatures</h1>
        <Link to="/applications/new" className="button button-primary">
          Nouvelle candidature
        </Link>
      </div>
      <div className="toolbar">
        <div className="field field-inline">
          <label htmlFor="status-filter">Filtrer par statut</label>
          <select
            id="status-filter"
            value={knownStatus}
            onChange={(e) => handleStatusChange(e.target.value)}
            disabled={options.data === undefined}
          >
            <option value="">Tous les statuts</option>
            {statuses.map((s) => (
              <option key={s.code} value={s.code}>
                {s.label}
              </option>
            ))}
          </select>
        </div>
      </div>
      <ResourceGate resource={applications}>
        {(list) =>
          list.length === 0 ? (
            <EmptyState>
              {knownStatus ? (
                <p>Aucune candidature avec ce statut.</p>
              ) : (
                <>
                  <p>Aucune candidature pour l'instant.</p>
                  <Link to="/applications/new">Créer une première candidature</Link>
                </>
              )}
            </EmptyState>
          ) : (
            <ApplicationTable applications={list} caption="Liste des candidatures" />
          )
        }
      </ResourceGate>
    </>
  );
}
