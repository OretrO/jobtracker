import { useState, type FormEvent } from 'react';
import { addContact, deleteContact, formErrorsFrom, NO_FORM_ERRORS, toRequestError, type FormErrors } from '../../api';
import { FormMessage, TextField } from '../../components/Field';
import { EmptyState, ErrorNotice, SuccessNotice } from '../../components/States';
import { emptyToNull, isWebUrl } from '../../format';
import type { ContactRequest, ContactView } from '../../types';

type Values = Record<keyof ContactRequest, string>;

const EMPTY: Values = { fullName: '', position: '', email: '', phone: '', linkedinUrl: '' };

interface ContactSectionProps {
  companyId: number;
  initialContacts: ContactView[];
}

export function ContactSection({ companyId, initialContacts }: ContactSectionProps) {
  const [contacts, setContacts] = useState(initialContacts);
  const [values, setValues] = useState<Values>(EMPTY);
  const [errors, setErrors] = useState<FormErrors>(NO_FORM_ERRORS);
  const [saving, setSaving] = useState(false);
  const [deletingId, setDeletingId] = useState<number | null>(null);
  const [listError, setListError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const set = (field: keyof Values) => (value: string) => setValues((v) => ({ ...v, [field]: value }));

  async function handleAdd(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setErrors(NO_FORM_ERRORS);
    setSuccess(null);
    try {
      const created = await addContact(companyId, {
        fullName: emptyToNull(values.fullName),
        position: emptyToNull(values.position),
        email: emptyToNull(values.email),
        phone: emptyToNull(values.phone),
        linkedinUrl: emptyToNull(values.linkedinUrl),
      });
      setContacts((list) => [...list, created]);
      setValues(EMPTY);
      setSuccess(`Contact « ${created.fullName} » ajouté.`);
    } catch (error) {
      setErrors(formErrorsFrom(error));
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(contact: ContactView) {
    if (!window.confirm(`Supprimer le contact « ${contact.fullName} » ?`)) return;
    setDeletingId(contact.id);
    setListError(null);
    setSuccess(null);
    try {
      await deleteContact(companyId, contact.id);
      setContacts((list) => list.filter((c) => c.id !== contact.id));
      setSuccess(`Contact « ${contact.fullName} » supprimé.`);
    } catch (error) {
      setListError(toRequestError(error).message);
    } finally {
      setDeletingId(null);
    }
  }

  const fe = errors.fieldErrors;

  return (
    <section className="card" aria-labelledby="contacts-title">
      <h2 id="contacts-title">Contacts</h2>
      {listError && <ErrorNotice message={listError} />}
      {success && <SuccessNotice>{success}</SuccessNotice>}
      {contacts.length === 0 ? (
        <EmptyState>
          <p>Aucun contact pour cette entreprise.</p>
        </EmptyState>
      ) : (
        <ul className="contact-list">
          {contacts.map((contact) => (
            <li key={contact.id} className="contact">
              <div>
                <p className="contact-name">
                  {contact.fullName}
                  {contact.position && <span className="muted"> · {contact.position}</span>}
                </p>
                <ul className="contact-links">
                  {contact.email && (
                    <li>
                      <a href={`mailto:${contact.email}`}>{contact.email}</a>
                    </li>
                  )}
                  {contact.phone && (
                    <li>
                      <a href={`tel:${contact.phone.replace(/\s+/g, '')}`}>{contact.phone}</a>
                    </li>
                  )}
                  {isWebUrl(contact.linkedinUrl) && (
                    <li>
                      <a href={contact.linkedinUrl} target="_blank" rel="noopener noreferrer">
                        Profil LinkedIn
                      </a>
                    </li>
                  )}
                </ul>
              </div>
              <button
                type="button"
                className="button button-small button-danger"
                onClick={() => handleDelete(contact)}
                disabled={deletingId === contact.id}
                aria-label={`Supprimer le contact ${contact.fullName}`}
              >
                {deletingId === contact.id ? 'Suppression…' : 'Supprimer'}
              </button>
            </li>
          ))}
        </ul>
      )}

      <form className="form subform" onSubmit={handleAdd} noValidate aria-labelledby="contact-form-title">
        <h3 id="contact-form-title">Ajouter un contact</h3>
        <FormMessage message={errors.message} />
        <div className="form-row">
          <TextField id="contact-fullName" label="Nom complet" required value={values.fullName} onChange={set('fullName')} error={fe.fullName} maxLength={100} />
          <TextField id="contact-position" label="Poste" value={values.position} onChange={set('position')} error={fe.position} maxLength={100} />
        </div>
        <div className="form-row">
          <TextField id="contact-email" label="Email" type="email" value={values.email} onChange={set('email')} error={fe.email} maxLength={150} />
          <TextField id="contact-phone" label="Téléphone" type="tel" value={values.phone} onChange={set('phone')} error={fe.phone} maxLength={30} />
        </div>
        <TextField
          id="contact-linkedinUrl"
          label="Profil LinkedIn"
          type="url"
          value={values.linkedinUrl}
          onChange={set('linkedinUrl')}
          error={fe.linkedinUrl}
          maxLength={255}
        />
        <div className="form-actions">
          <button type="submit" className="button button-primary" disabled={saving}>
            {saving ? 'Ajout…' : 'Ajouter le contact'}
          </button>
        </div>
      </form>
    </section>
  );
}
