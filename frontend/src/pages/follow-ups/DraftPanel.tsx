import { useEffect, useState } from 'react';
import { getFollowUpDraft } from '../../api';
import { ResourceGate } from '../../components/States';
import { useResource } from '../../hooks/useResource';

type CopyState = 'idle' | 'copied' | 'failed';
type CopyTarget = 'subject' | 'body';

export function DraftPanel({ id, applicationId }: { id: string; applicationId: number }) {
  const draft = useResource(() => getFollowUpDraft(applicationId), [applicationId]);
  const [copyState, setCopyState] = useState<CopyState>('idle');
  const [copyTarget, setCopyTarget] = useState<CopyTarget>('body');

  useEffect(() => {
    if (copyState !== 'copied') return;
    const timer = window.setTimeout(() => setCopyState('idle'), 2500);
    return () => window.clearTimeout(timer);
  }, [copyState]);

  async function handleCopy(target: CopyTarget, text: string) {
    setCopyTarget(target);
    try {
      await navigator.clipboard.writeText(text);
      setCopyState('copied');
    } catch {
      setCopyState('failed');
    }
  }

  return (
    <div id={id} className="draft">
      <ResourceGate resource={draft}>
        {(d) => (
          <div className="form">
            <div className="field">
              <span className="label">Destinataire</span>
              <p className="draft-to">{d.to ?? "Aucun email de contact renseigné : ajoutez le destinataire vous-même."}</p>
            </div>
            <div className="field">
              <label htmlFor={`${id}-subject`}>Objet</label>
              <div className="input-with-action">
                <input id={`${id}-subject`} type="text" value={d.subject} readOnly />
                <button type="button" className="button" onClick={() => handleCopy('subject', d.subject)}>
                  {copyState === 'copied' && copyTarget === 'subject' ? 'Copié !' : "Copier l'objet"}
                </button>
              </div>
            </div>
            <div className="field">
              <label htmlFor={`${id}-body`}>Message</label>
              <textarea id={`${id}-body`} value={d.body} readOnly rows={9} />
            </div>
            <div className="form-actions">
              <button type="button" className="button" onClick={() => handleCopy('body', d.body)}>
                {copyState === 'copied' && copyTarget === 'body' ? 'Copié !' : 'Copier'}
              </button>
              <span className="copy-status" role="status">
                {copyState === 'copied' && (copyTarget === 'subject' ? 'Objet copié dans le presse-papiers.' : 'Message copié dans le presse-papiers.')}
                {copyState === 'failed' && 'Copie impossible : sélectionnez le texte et copiez-le manuellement.'}
              </span>
            </div>
          </div>
        )}
      </ResourceGate>
    </div>
  );
}
