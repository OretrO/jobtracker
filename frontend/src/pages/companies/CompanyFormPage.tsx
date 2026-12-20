import { useEffect, useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams } from 'react-router';
import {
  createCompany,
  formErrorsFrom,
  getCompany,
  NO_FORM_ERRORS,
  toRequestError,
  updateCompany,
  type ApiRequestError,
  type FormErrors,
} from '../../api';
import { FormMessage, TextAreaField, TextField } from '../../components/Field';
import { ErrorNotice, Loading, NotFound } from '../../components/States';
import { emptyToNull } from '../../format';
import type { CompanyDetail, CompanyRequest } from '../../types';

type Values = Record<keyof CompanyRequest, string>;

const EMPTY: Values = { name: '', website: '', sector: '', city: '', notes: '' };

function toValues(company: CompanyDetail): Values {
  return {
    name: company.name,
    website: company.website ?? '',
    sector: company.sector ?? '',
    city: company.city ?? '',
    notes: company.notes ?? '',
  };
}

function toRequest(values: Values): CompanyRequest {
  return {
    name: emptyToNull(values.name),
    website: emptyToNull(values.website),
    sector: emptyToNull(values.sector),
    city: emptyToNull(values.city),
    notes: emptyToNull(values.notes),
  };
}

export function CompanyFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [values, setValues] = useState<Values>(EMPTY);
  const [loaded, setLoaded] = useState(id === undefined);
  const [loadError, setLoadError] = useState<ApiRequestError | null>(null);
  const [attempt, setAttempt] = useState(0);
  const [errors, setErrors] = useState<FormErrors>(NO_FORM_ERRORS);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (id === undefined) return;
    let active = true;
    setLoadError(null);
    getCompany(id).then(
      (company) => {
        if (!active) return;
        setValues(toValues(company));
        setLoaded(true);
      },
      (error: unknown) => active && setLoadError(toRequestError(error)),
    );
    return () => {
      active = false;
    };
  }, [id, attempt]);

  const set = (field: keyof Values) => (value: string) => setValues((v) => ({ ...v, [field]: value }));

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setSubmitting(true);
    setErrors(NO_FORM_ERRORS);
    try {
      const body = toRequest(values);
      const saved = id === undefined ? await createCompany(body) : await updateCompany(id, body);
      navigate(`/companies/${saved.id}`);
    } catch (error) {
      setErrors(formErrorsFrom(error));
      setSubmitting(false);
    }
  }

  if (loadError?.isNotFound) return <NotFound />;
  if (loadError) return <ErrorNotice message={loadError.message} onRetry={() => setAttempt((n) => n + 1)} />;
  if (!loaded) return <Loading />;

  const fe = errors.fieldErrors;
  const cancelTo = id === undefined ? '/companies' : `/companies/${id}`;

  return (
    <>
      <div className="page-header">
        <h1>{id === undefined ? 'Nouvelle entreprise' : "Modifier l'entreprise"}</h1>
      </div>
      <form className="card form" onSubmit={handleSubmit} noValidate>
        <FormMessage message={errors.message} />
        <TextField id="name" label="Nom" required value={values.name} onChange={set('name')} error={fe.name} maxLength={100} />
        <TextField
          id="website"
          label="Site web"
          type="url"
          value={values.website}
          onChange={set('website')}
          error={fe.website}
          maxLength={255}
          hint="Adresse complète, par exemple https://www.exemple.fr"
        />
        <div className="form-row">
          <TextField id="sector" label="Secteur" value={values.sector} onChange={set('sector')} error={fe.sector} maxLength={100} />
          <TextField id="city" label="Ville" value={values.city} onChange={set('city')} error={fe.city} maxLength={100} />
        </div>
        <TextAreaField id="notes" label="Notes" value={values.notes} onChange={set('notes')} error={fe.notes} maxLength={2000} rows={5} />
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
