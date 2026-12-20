import type { ApiError } from '../types';

const UNREACHABLE = 'Impossible de joindre le serveur.';
const GENERIC = 'Une erreur inattendue est survenue.';
const FALLBACK_MESSAGES: Record<number, string> = {
  400: 'Requête invalide.',
  404: 'Ressource introuvable.',
  422: 'Le formulaire contient des erreurs.',
};

export class ApiRequestError extends Error {
  readonly status: number;
  readonly apiError: ApiError;

  constructor(status: number, apiError: ApiError) {
    super(apiError.message);
    this.name = 'ApiRequestError';
    this.status = status;
    this.apiError = apiError;
  }

  get isNotFound(): boolean {
    return this.status === 404;
  }
}

export interface FormErrors {
  message: string | null;
  fieldErrors: Record<string, string>;
}

export const NO_FORM_ERRORS: FormErrors = { message: null, fieldErrors: {} };

export function toRequestError(error: unknown): ApiRequestError {
  if (error instanceof ApiRequestError) return error;
  return new ApiRequestError(0, { message: GENERIC, fieldErrors: {} });
}

export function formErrorsFrom(error: unknown): FormErrors {
  const { status, apiError } = toRequestError(error);
  return { message: apiError.message, fieldErrors: status === 422 ? apiError.fieldErrors : {} };
}

function isApiError(value: unknown): value is ApiError {
  return typeof value === 'object' && value !== null && typeof (value as { message?: unknown }).message === 'string';
}

function failure(status: number, message: string): ApiRequestError {
  return new ApiRequestError(status, { message, fieldErrors: {} });
}

async function readJson(response: Response): Promise<unknown> {
  const text = await response.text();
  if (text === '') return null;
  try {
    return JSON.parse(text);
  } catch {
    return undefined;
  }
}

export async function request<T>(method: string, url: string, body?: unknown): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  let response: Response;
  let payload: unknown;
  try {
    response = await fetch(url, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
    payload = response.status === 204 ? null : await readJson(response);
  } catch {
    throw failure(0, UNREACHABLE);
  }

  if (response.ok) {
    if (payload === undefined) throw failure(response.status, GENERIC);
    return payload as T;
  }
  if (isApiError(payload)) {
    throw new ApiRequestError(response.status, {
      message: payload.message,
      fieldErrors: payload.fieldErrors ?? {},
    });
  }
  // A 5xx without an ApiError body comes from the dev proxy or a gateway, not from the API.
  if (response.status >= 500) throw failure(response.status, UNREACHABLE);
  throw failure(response.status, FALLBACK_MESSAGES[response.status] ?? GENERIC);
}
