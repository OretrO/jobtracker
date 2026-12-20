import { useState, type FormEvent } from 'react';
import { addEvent, formErrorsFrom, NO_FORM_ERRORS, type FormErrors } from '../../api';
import { FormMessage, SelectField, TextAreaField, TextField } from '../../components/Field';
import { EmptyState, ErrorNotice, Loading, ResourceGate } from '../../components/States';
import { formatDateTime, emptyToNull, nowForInput } from '../../format';
import type { Resource } from '../../hooks/useResource';
import type { EventType, EventView, Option } from '../../types';

interface TimelineProps {
  applicationId: number;
  events: Resource<EventView[]>;
  eventTypes: Option[] | undefined;
  eventTypesError: string | null;
  onRetryEventTypes: () => void;
  onAdded: () => void;
}

export function Timeline({ applicationId, events, eventTypes, eventTypesError, onRetryEventTypes, onAdded }: TimelineProps) {
  return (
    <section className="card" aria-labelledby="timeline-title">
      <h2 id="timeline-title">Historique</h2>
      {eventTypes ? (
        <EventForm applicationId={applicationId} eventTypes={eventTypes} onAdded={onAdded} />
      ) : eventTypesError ? (
        <ErrorNotice message={eventTypesError} onRetry={onRetryEventTypes} />
      ) : (
        <Loading />
      )}
      <ResourceGate resource={events}>
        {(list) =>
          list.length === 0 ? (
            <EmptyState>
              <p>Aucun échange pour l'instant.</p>
            </EmptyState>
          ) : (
            <ol className="timeline">
              {list.map((event) => (
                <li key={event.id} className={`timeline-item timeline-${event.type.toLowerCase()}`}>
                  <p className="timeline-meta">
                    <span className="event-type">{event.typeLabel}</span>
                    <time dateTime={event.occurredAt}>{formatDateTime(event.occurredAt)}</time>
                  </p>
                  <p className="multiline">{eventText(event)}</p>
                </li>
              ))}
            </ol>
          )
        }
      </ResourceGate>
    </section>
  );
}

function eventText(event: EventView): string {
  if (event.content) return event.content;
  if (event.fromStatusLabel && event.toStatusLabel) return `Statut : ${event.fromStatusLabel} → ${event.toStatusLabel}`;
  return '—';
}

interface EventFormProps {
  applicationId: number;
  eventTypes: Option[];
  onAdded: () => void;
}

function EventForm({ applicationId, eventTypes, onAdded }: EventFormProps) {
  const [type, setType] = useState(eventTypes[0]?.code ?? '');
  const [occurredAt, setOccurredAt] = useState(nowForInput);
  const [content, setContent] = useState('');
  const [errors, setErrors] = useState<FormErrors>(NO_FORM_ERRORS);
  const [saving, setSaving] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setErrors(NO_FORM_ERRORS);
    try {
      await addEvent(applicationId, {
        type: (type || null) as EventType | null,
        occurredAt: occurredAt || null,
        content: emptyToNull(content),
      });
      setContent('');
      setOccurredAt(nowForInput());
      onAdded();
    } catch (error) {
      setErrors(formErrorsFrom(error));
    } finally {
      setSaving(false);
    }
  }

  const fe = errors.fieldErrors;

  return (
    <form className="form subform" onSubmit={handleSubmit} noValidate aria-labelledby="event-form-title">
      <h3 id="event-form-title">Ajouter un échange</h3>
      <FormMessage message={errors.message} />
      <div className="form-row">
        <SelectField id="event-type" label="Type" required value={type} onChange={setType} options={eventTypes} placeholder="— Choisir —" error={fe.type} />
        <TextField id="event-occurredAt" label="Date et heure" type="datetime-local" required value={occurredAt} onChange={setOccurredAt} error={fe.occurredAt} />
      </div>
      <TextAreaField id="event-content" label="Contenu" required value={content} onChange={setContent} error={fe.content} maxLength={2000} rows={3} />
      <div className="form-actions">
        <button type="submit" className="button button-primary" disabled={saving}>
          {saving ? 'Ajout…' : "Ajouter à l'historique"}
        </button>
      </div>
    </form>
  );
}
