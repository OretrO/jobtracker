import type {
  ApplicationDetail,
  ApplicationRequest,
  ApplicationSummary,
  CompanyDetail,
  CompanyRequest,
  CompanySummary,
  ContactRequest,
  ContactView,
  CountView,
  EventRequest,
  EventView,
  FollowUpDraft,
  FollowUpList,
  Option,
  OptionsView,
  StatsView,
  StatusChangeRequest,
} from '../types';
import { request } from './client';

export { ApiRequestError, NO_FORM_ERRORS, formErrorsFrom, toRequestError } from './client';
export type { FormErrors } from './client';

type Id = number | string;

const seg = (id: Id) => encodeURIComponent(String(id));

function withQuery(path: string, params: Record<string, string | undefined>): string {
  const query = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    if (value) query.set(key, value);
  }
  const text = query.toString();
  return text ? `${path}?${text}` : path;
}

// Common
export const getOptions = () => request<OptionsView>('GET', '/api/options');
export const getFollowUpCount = () => request<CountView>('GET', '/api/follow-ups/count');

// F1 - Companies and contacts
export const listCompanies = (q?: string) => request<CompanySummary[]>('GET', withQuery('/api/companies', { q }));
export const createCompany = (body: CompanyRequest) => request<CompanyDetail>('POST', '/api/companies', body);
export const getCompany = (id: Id) => request<CompanyDetail>('GET', `/api/companies/${seg(id)}`);
export const updateCompany = (id: Id, body: CompanyRequest) =>
  request<CompanyDetail>('PUT', `/api/companies/${seg(id)}`, body);
export const listContacts = (companyId: Id) =>
  request<ContactView[]>('GET', `/api/companies/${seg(companyId)}/contacts`);
export const addContact = (companyId: Id, body: ContactRequest) =>
  request<ContactView>('POST', `/api/companies/${seg(companyId)}/contacts`, body);
export const deleteContact = (companyId: Id, contactId: Id) =>
  request<void>('DELETE', `/api/companies/${seg(companyId)}/contacts/${seg(contactId)}`);
export const getCompanyOptions = () => request<Option[]>('GET', '/api/companies/options');

// F2 - Applications and statuses
export const listApplications = (status?: string) =>
  request<ApplicationSummary[]>('GET', withQuery('/api/applications', { status }));
export const createApplication = (body: ApplicationRequest) =>
  request<ApplicationDetail>('POST', '/api/applications', body);
export const getApplication = (id: Id) => request<ApplicationDetail>('GET', `/api/applications/${seg(id)}`);
export const updateApplication = (id: Id, body: ApplicationRequest) =>
  request<ApplicationDetail>('PUT', `/api/applications/${seg(id)}`, body);
export const changeStatus = (id: Id, body: StatusChangeRequest) =>
  request<ApplicationDetail>('POST', `/api/applications/${seg(id)}/status`, body);

// F3 - Timeline
export const listEvents = (applicationId: Id) =>
  request<EventView[]>('GET', `/api/applications/${seg(applicationId)}/events`);
export const addEvent = (applicationId: Id, body: EventRequest) =>
  request<EventView>('POST', `/api/applications/${seg(applicationId)}/events`, body);

// F4 - Follow-ups
export const listFollowUps = () => request<FollowUpList>('GET', '/api/follow-ups');
export const detectFollowUps = () => request<FollowUpList>('POST', '/api/follow-ups/detect');
export const getFollowUpDraft = (applicationId: Id) =>
  request<FollowUpDraft>('GET', `/api/follow-ups/${seg(applicationId)}/draft`);
export const markFollowUpDone = (applicationId: Id) =>
  request<void>('POST', `/api/follow-ups/${seg(applicationId)}/done`);

// F5 - Statistics
export const getStats = () => request<StatsView>('GET', '/api/stats');
