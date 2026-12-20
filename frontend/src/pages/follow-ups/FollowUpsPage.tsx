import { useState } from 'react';
import { Link } from 'react-router';
import { detectFollowUps, listFollowUps, markFollowUpDone, toRequestError } from '../../api';
import { useFollowUpCount } from '../../components/FollowUpCount';
import { EmptyState, ErrorNotice, ResourceGate, SuccessNotice } from '../../components/States';
import { formatDate, orDash } from '../../format';
import { useResource } from '../../hooks/useResource';
import type { FollowUpView } from '../../types';
import { DraftPanel } from './DraftPanel';

export function FollowUpsPage() {
  const followUps = useResource(listFollowUps, []);
  const { refresh: refreshCount } = useFollowUpCount();
  const [detecting, setDetecting] = useState(false);
  const [doneId, setDoneId] = useState<number | null>(null);
  const [openDraftId, setOpenDraftId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  async function handleDetect() {
    setDetecting(true);
    setError(null);
    setSuccess(null);
    try {
      const result = await detectFollowUps();
      followUps.replace(result);
      const n = result.items.length;
      setSuccess(n === 0 ? 'Détection terminée : rien à relancer.' : `Détection terminée : ${n} candidature${n > 1 ? 's' : ''} à relancer.`);
      refreshCount();
    } catch (e) {
      setError(toRequestError(e).message);
    } finally {
      setDetecting(false);
    }
  }

  async function handleDone(item: FollowUpView) {
    setDoneId(item.applicationId);
    setError(null);
    setSuccess(null);
    try {
      await markFollowUpDone(item.applicationId);
      followUps.setData((data) => ({ ...data, items: data.items.filter((i) => i.applicationId !== item.applicationId) }));
      if (openDraftId === item.applicationId) setOpenDraftId(null);
      setSuccess(`Relance enregistrée pour « ${item.position} » chez ${item.companyName}.`);
      refreshCount();
    } catch (e) {
      setError(toRequestError(e).message);
    } finally {
      setDoneId(null);
    }
  }

  return (
    <>
      <div className="page-header">
        <h1>À relancer</h1>
        <button type="button" className="button button-primary" onClick={handleDetect} disabled={detecting}>
          {detecting ? 'Détection…' : 'Détecter maintenant'}
        </button>
      </div>
      {error && <ErrorNotice message={error} />}
      {success && <SuccessNotice>{success}</SuccessNotice>}
      <ResourceGate resource={followUps}>
        {(data) => (
          <>
            <p className="muted">
              Candidatures au statut « Postulée » sans activité depuis {data.delayDays} jours ou plus. Rien n'est envoyé
              automatiquement : copiez le brouillon dans votre messagerie.
            </p>
            {data.items.length === 0 ? (
              <EmptyState>
                <p>Rien à relancer.</p>
              </EmptyState>
            ) : (
              <ul className="follow-up-list">
                {data.items.map((item) => (
                  <FollowUpItem
                    key={item.applicationId}
                    item={item}
                    draftOpen={openDraftId === item.applicationId}
                    onToggleDraft={() => setOpenDraftId((cur) => (cur === item.applicationId ? null : item.applicationId))}
                    onDone={() => handleDone(item)}
                    marking={doneId === item.applicationId}
                  />
                ))}
              </ul>
            )}
          </>
        )}
      </ResourceGate>
    </>
  );
}

interface FollowUpItemProps {
  item: FollowUpView;
  draftOpen: boolean;
  onToggleDraft: () => void;
  onDone: () => void;
  marking: boolean;
}

function FollowUpItem({ item, draftOpen, onToggleDraft, onDone, marking }: FollowUpItemProps) {
  const panelId = `draft-${item.applicationId}`;
  const days = item.daysSinceLastActivity;
  return (
    <li className="card follow-up">
      <div className="follow-up-main">
        <div>
          <h2 className="follow-up-title">
            <Link to={`/applications/${item.applicationId}`}>{item.position}</Link>
            <span className="muted"> · {item.companyName}</span>
          </h2>
          <dl className="inline-details">
            <div>
              <dt>Contact</dt>
              <dd>{orDash(item.contactName)}</dd>
            </div>
            <div>
              <dt>Candidature</dt>
              <dd>{formatDate(item.appliedOn)}</dd>
            </div>
            <div>
              <dt>Dernière activité</dt>
              <dd>{formatDate(item.lastActivityOn)}</dd>
            </div>
            <div>
              <dt>Sans activité</dt>
              <dd>
                {days} jour{days > 1 ? 's' : ''}
              </dd>
            </div>
          </dl>
        </div>
        <div className="actions">
          <button type="button" className="button" onClick={onToggleDraft} aria-expanded={draftOpen} aria-controls={panelId}>
            {draftOpen ? 'Masquer le brouillon' : 'Voir le brouillon'}
          </button>
          <button type="button" className="button button-primary" onClick={onDone} disabled={marking}>
            {marking ? 'Enregistrement…' : 'Marquer comme relancée'}
          </button>
        </div>
      </div>
      {draftOpen && <DraftPanel id={panelId} applicationId={item.applicationId} />}
    </li>
  );
}
