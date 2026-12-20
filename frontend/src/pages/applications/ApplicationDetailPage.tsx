import { useState } from 'react';
import { Link, useParams } from 'react-router';
import { changeStatus, getApplication, getOptions, listEvents, toRequestError } from '../../api';
import { useFollowUpCount } from '../../components/FollowUpCount';
import { ErrorNotice, ResourceGate } from '../../components/States';
import { FollowUpTag, StatusBadge } from '../../components/StatusBadge';
import { formatDate, isWebUrl, orDash } from '../../format';
import { useResource } from '../../hooks/useResource';
import type { ApplicationDetail } from '../../types';
import { Timeline } from './Timeline';

export function ApplicationDetailPage() {
  const { id = '' } = useParams();
  const detail = useResource(() => getApplication(id), [id]);
  const events = useResource(() => listEvents(id), [id]);
  const options = useResource(getOptions, []);
  const { refresh: refreshCount } = useFollowUpCount();

  function handleChanged() {
    detail.reload();
    events.reload();
    refreshCount();
  }

  return (
    <ResourceGate resource={detail}>
      {(app) => (
        <>
          <ApplicationHeader app={app} />
          <ApplicationInfo app={app} />
          <StatusSection key={app.id} app={app} onChanged={handleChanged} />
          <Timeline
            applicationId={app.id}
            events={events}
            eventTypes={options.data?.eventTypes}
            eventTypesError={options.error?.message ?? null}
            onRetryEventTypes={options.reload}
            onAdded={handleChanged}
          />
        </>
      )}
    </ResourceGate>
  );
}

function ApplicationHeader({ app }: { app: ApplicationDetail }) {
  return (
    <div className="page-header">
      <div>
        <p className="breadcrumb">
          <Link to="/applications">Candidatures</Link> / <Link to={`/companies/${app.companyId}`}>{app.companyName}</Link>
        </p>
        <h1>{app.position}</h1>
        <p className="header-meta">
          <StatusBadge status={app.status} label={app.statusLabel} />
          {app.followUpDue && <FollowUpTag />}
        </p>
      </div>
      <div className="actions">
        <Link to={`/applications/${app.id}/edit`} className="button">
          Modifier
        </Link>
      </div>
    </div>
  );
}

function ApplicationInfo({ app }: { app: ApplicationDetail }) {
  return (
    <section className="card" aria-labelledby="application-info-title">
      <h2 id="application-info-title">Informations</h2>
      <dl className="details">
        <div>
          <dt>Entreprise</dt>
          <dd>
            <Link to={`/companies/${app.companyId}`}>{app.companyName}</Link>
          </dd>
        </div>
        <div>
          <dt>Contact</dt>
          <dd>
            {orDash(app.contactName)}
            {app.contactEmail && (
              <>
                {' '}
                (<a href={`mailto:${app.contactEmail}`}>{app.contactEmail}</a>)
              </>
            )}
          </dd>
        </div>
        <div>
          <dt>Type de contrat</dt>
          <dd>{app.typeLabel}</dd>
        </div>
        <div>
          <dt>Source</dt>
          <dd>{app.sourceLabel}</dd>
        </div>
        <div>
          <dt>Date de candidature</dt>
          <dd>{formatDate(app.appliedOn)}</dd>
        </div>
        <div>
          <dt>Offre</dt>
          <dd>
            {isWebUrl(app.offerUrl) ? (
              <a href={app.offerUrl} target="_blank" rel="noopener noreferrer">
                Voir l'offre
              </a>
            ) : (
              '—'
            )}
          </dd>
        </div>
      </dl>
    </section>
  );
}

function StatusSection({ app, onChanged }: { app: ApplicationDetail; onChanged: () => void }) {
  const [pending, setPending] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function handleChange(code: string) {
    setPending(code);
    setError(null);
    try {
      await changeStatus(app.id, { status: code as ApplicationDetail['status'] });
      onChanged();
    } catch (e) {
      setError(toRequestError(e).message);
    } finally {
      setPending(null);
    }
  }

  return (
    <section className="card" aria-labelledby="status-title">
      <h2 id="status-title">Statut</h2>
      <p>
        Statut actuel : <StatusBadge status={app.status} label={app.statusLabel} />
      </p>
      {error && <ErrorNotice message={error} />}
      {app.nextStatuses.length === 0 ? (
        <p className="muted">Statut final : aucun changement possible.</p>
      ) : (
        <div className="status-actions" role="group" aria-label="Changer le statut">
          <span className="muted">Passer à :</span>
          {app.nextStatuses.map((next) => (
            <button
              key={next.code}
              type="button"
              className="button"
              onClick={() => handleChange(next.code)}
              disabled={pending !== null}
            >
              {pending === next.code ? 'Mise à jour…' : next.label}
            </button>
          ))}
        </div>
      )}
    </section>
  );
}
