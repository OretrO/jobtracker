// Mirror of the backend DTOs (docs/api-contract.md, section 2). Keep in sync.

export type ApplicationStatus =
  | 'A_POSTULER'
  | 'POSTULEE'
  | 'ENTRETIEN'
  | 'OFFRE'
  | 'ACCEPTEE'
  | 'REFUSEE'
  | 'SANS_REPONSE';

export type ContractType = 'STAGE' | 'ALTERNANCE';

export type ApplicationSource =
  | 'LINKEDIN'
  | 'INDEED'
  | 'WELCOME_TO_THE_JUNGLE'
  | 'SITE_ENTREPRISE'
  | 'CANDIDATURE_SPONTANEE'
  | 'RESEAU'
  | 'ECOLE'
  | 'AUTRE';

export type EventType = 'EMAIL' | 'APPEL' | 'ENTRETIEN' | 'NOTE' | 'CHANGEMENT_STATUT';

// Input DTOs

export interface CompanyRequest {
  name: string | null;
  website: string | null;
  sector: string | null;
  city: string | null;
  notes: string | null;
}

export interface ContactRequest {
  fullName: string | null;
  position: string | null;
  email: string | null;
  phone: string | null;
  linkedinUrl: string | null;
}

export interface ApplicationRequest {
  companyId: number | null;
  contactId: number | null;
  position: string | null;
  type: ContractType | null;
  offerUrl: string | null;
  appliedOn: string | null;
  source: ApplicationSource | null;
}

export interface StatusChangeRequest {
  status: ApplicationStatus | null;
}

export interface EventRequest {
  type: EventType | null;
  occurredAt: string | null;
  content: string | null;
}

// Output DTOs

export interface Option {
  code: string;
  label: string;
}

export interface CompanySummary {
  id: number;
  name: string;
  sector: string | null;
  city: string | null;
  contactCount: number;
  applicationCount: number;
}

export interface ContactView {
  id: number;
  fullName: string;
  position: string | null;
  email: string | null;
  phone: string | null;
  linkedinUrl: string | null;
}

export interface ApplicationSummary {
  id: number;
  companyId: number;
  companyName: string;
  position: string;
  typeLabel: string;
  status: ApplicationStatus;
  statusLabel: string;
  appliedOn: string | null;
  sourceLabel: string;
  followUpDue: boolean;
}

export interface CompanyDetail {
  id: number;
  name: string;
  website: string | null;
  sector: string | null;
  city: string | null;
  notes: string | null;
  contacts: ContactView[];
  applications: ApplicationSummary[];
}

export interface ApplicationDetail {
  id: number;
  companyId: number;
  companyName: string;
  contactId: number | null;
  contactName: string | null;
  contactEmail: string | null;
  position: string;
  type: ContractType;
  typeLabel: string;
  offerUrl: string | null;
  appliedOn: string | null;
  source: ApplicationSource;
  sourceLabel: string;
  status: ApplicationStatus;
  statusLabel: string;
  nextStatuses: Option[];
  followUpDue: boolean;
}

export interface EventView {
  id: number;
  type: EventType;
  typeLabel: string;
  occurredAt: string;
  content: string | null;
  fromStatusLabel: string | null;
  toStatusLabel: string | null;
}

export interface FollowUpView {
  applicationId: number;
  companyName: string;
  position: string;
  contactName: string | null;
  appliedOn: string | null;
  lastActivityOn: string | null;
  daysSinceLastActivity: number;
}

export interface FollowUpDraft {
  applicationId: number;
  to: string | null;
  subject: string;
  body: string;
}

export interface LabelCount {
  label: string;
  count: number;
}

export interface StatsView {
  total: number;
  byStatus: LabelCount[];
  byMonth: LabelCount[];
  responseRate: number | null;
  interviewRate: number | null;
  bySource: LabelCount[];
}

export interface OptionsView {
  types: Option[];
  sources: Option[];
  statuses: Option[];
  eventTypes: Option[];
}

export interface FollowUpList {
  delayDays: number;
  items: FollowUpView[];
}

export interface CountView {
  count: number;
}

export interface ApiError {
  message: string;
  fieldErrors: Record<string, string>;
}
