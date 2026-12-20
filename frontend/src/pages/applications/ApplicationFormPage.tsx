import { useCallback, useEffect, useRef, useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router';
import {
  createApplication,
  formErrorsFrom,
  getApplication,
  getCompanyOptions,
  getOptions,
  listContacts,
  NO_FORM_ERRORS,
  toRequestError,
  updateApplication,
  type ApiRequestError,
  type FormErrors,
} from '../../api';
import { FormMessage, SelectField, TextField } from '../../components/Field';
import { ErrorNotice, Loading, NotFound } from '../../components/States';
import { emptyToNull, todayForInput } from '../../format';
import { useResource } from '../../hooks/useResource';
import type { ApplicationDetail, ApplicationRequest, ApplicationSource, ContactView, ContractType, Option } from '../../types';

type Values = Record<keyof ApplicationRequest, string>;
type ContactsState = 'idle' | 'loading' | 'error';

const EMPTY: Values = { companyId: '', contactId: '', position: '', type: '', offerUrl: '', appliedOn: '', source: '' };

function toValues(app: ApplicationDetail): Values {
  return {
    companyId: String(app.companyId),
    contactId: app.contactId === null ? '' : String(app.contactId),
    position: app.position,
    type: app.type,
    offerUrl: app.offerUrl ?? '',
    appliedOn: app.appliedOn ?? '',
    source: app.source,
  };
}

function toRequest(values: Values): ApplicationRequest {
  return {
    companyId: values.companyId ? Number(values.companyId) : null,
    contactId: values.contactId ? Number(values.contactId) : null,
    position: emptyToNull(values.position),
    type: (values.type || null) as ContractType | null,
    offerUrl: emptyToNull(values.offerUrl),
    appliedOn: values.appliedOn || null,
    source: (values.source || null) as ApplicationSource | null,
  };
}

const toOptions = (contacts: ContactView[]): Option[] => contacts.map((c) => ({ code: String(c.id), label: c.fullName }));

export function ApplicationFormPage() {
  const { id } = useParams();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const options = useResource(getOptions, []);
  const companies = useResource(getCompanyOptions, []);
  const [values, setValues] = useState<Values>(() => ({ ...EMPTY, companyId: searchParams.get('companyId') ?? '' }));
  const [loaded, setLoaded] = useState(id === undefined);
  const [loadError, setLoadError] = useState<ApiRequestError | null>(null);
  const [contacts, setContacts] = useState<ContactView[]>([]);
  const [contactsState, setContactsState] = useState<ContactsState>('idle');
  const [errors, setErrors] = useState<FormErrors>(NO_FORM_ERRORS);
  const [submitting, setSubmitting] = useState(false);
  const contactTicket = useRef(0);

  const loadContacts = useCallback((companyId: string) => {
    const ticket = ++contactTicket.current;
    setContacts([]);
    if (!companyId) {
      setContactsState('idle');
      return;
    }
    setContactsState('loading');
    listContacts(companyId).then(
      (list) => {
        if (ticket !== contactTicket.current) return;
        setContacts(list);
        setContactsState('idle');
      },
      () => ticket === contactTicket.current && setContactsState('error'),
    );
  }, []);

  useEffect(() => {
    if (id === undefined) {
      loadContacts(searchParams.get('companyId') ?? '');
      return;
    }
    let active = true;
    getApplication(id).then(
      (app) => {
        if (!active) return;
        setValues(toValues(app));
        setLoaded(true);
        loadContacts(String(app.companyId));
      },
      (error: unknown) => active && setLoadError(toRequestError(error)),
    );
    return () => {
      active = false;
    };
  }, [id, searchParams, loadContacts]);

  const set = (field: keyof Values) => (value: string) => setValues((v) => ({ ...v, [field]: value }));

  function handleCompanyChange(companyId: string) {
    setValues((v) => ({ ...v, companyId, contactId: '' }));
    loadContacts(companyId);
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setSubmitting(true);
    setErrors(NO_FORM_ERRORS);
    try {
      const body = toRequest(values);
      const saved = id === undefined ? await createApplication(body) : await updateApplication(id, body);
      navigate(`/applications/${saved.id}`);
    } catch (error) {
      setErrors(formErrorsFrom(error));
      setSubmitting(false);
    }
  }

  if (loadError?.isNotFound) return <NotFound />;
  if (loadError) return <ErrorNotice message={loadError.message} />;
  const listError = options.error ?? companies.error;
  if (listError) {
    return (
      <ErrorNotice
        message={listError.message}
        onRetry={() => {
          options.reload();
          companies.reload();
        }}
      />
    );
  }
  if (!loaded || options.data === undefined || companies.data === undefined) return <Loading />;

  const fe = errors.fieldErrors;
  const companyOptions = companies.data;
  const companyKnown = companyOptions.some((c) => c.code === values.companyId);
  const cancelTo = id === undefined ? '/applications' : `/applications/${id}`;

  return (
    <>
      <div className="page-header">
        <h1>{id === undefined ? 'Nouvelle candidature' : 'Modifier la candidature'}</h1>
      </div>
      <form className="card form" onSubmit={handleSubmit} noValidate>
        <FormMessage message={errors.message} />
        <div className="form-row">
          <SelectField
            id="companyId"
            label="Entreprise"
            required
            value={companyKnown ? values.companyId : ''}
            onChange={handleCompanyChange}
            options={companyOptions}
            placeholder="— Choisir une entreprise —"
            error={fe.companyId}
            hint={
              companyOptions.length === 0 ? (
                <>
                  Aucune entreprise enregistrée. <Link to="/companies/new">Créer une entreprise</Link>
                </>
              ) : undefined
            }
          />
          <SelectField
            id="contactId"
            label="Contact"
            value={values.contactId}
            onChange={set('contactId')}
            options={toOptions(contacts)}
            placeholder="— Aucun —"
            disabled={!companyKnown || contactsState === 'loading'}
            error={fe.contactId}
            hint={contactHint(companyKnown, contactsState, contacts.length)}
          />
        </div>
        <TextField id="position" label="Poste" required value={values.position} onChange={set('position')} error={fe.position} maxLength={150} />
        <div className="form-row">
          <SelectField id="type" label="Type de contrat" required value={values.type} onChange={set('type')} options={options.data.types} placeholder="— Choisir —" error={fe.type} />
          <SelectField id="source" label="Source" required value={values.source} onChange={set('source')} options={options.data.sources} placeholder="— Choisir —" error={fe.source} />
        </div>
        <div className="form-row">
          <TextField id="offerUrl" label="Lien de l'offre" type="url" value={values.offerUrl} onChange={set('offerUrl')} error={fe.offerUrl} maxLength={500} />
          <TextField id="appliedOn" label="Date de candidature" type="date" value={values.appliedOn} onChange={set('appliedOn')} error={fe.appliedOn} max={todayForInput()} />
        </div>
        {id !== undefined && <p className="muted">Le statut se modifie depuis la fiche de la candidature.</p>}
        <div className="form-actions">
          <button type="submit" className="button button-primary" disabled={submitting}>
            {submitting ? 'Enregistrement…' : 'Enregistrer'}
          </button>
          <Link to={cancelTo} className="button">
            Annuler
          </Link>
        </div>
      </form>
    </>
  );
}

function contactHint(companyKnown: boolean, state: ContactsState, count: number): string | undefined {
  if (!companyKnown) return "Choisissez d'abord une entreprise.";
  if (state === 'loading') return 'Chargement des contacts…';
  if (state === 'error') return 'Impossible de charger les contacts de cette entreprise.';
  if (count === 0) return 'Aucun contact pour cette entreprise.';
  return undefined;
}
