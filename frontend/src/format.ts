const DATE = /^(\d{4})-(\d{2})-(\d{2})/;
const DATE_TIME = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})/;

const pad = (n: number) => String(n).padStart(2, '0');

export function formatDate(value: string | null | undefined): string {
  if (!value) return '—';
  const m = DATE.exec(value);
  return m ? `${m[3]}/${m[2]}/${m[1]}` : value;
}

export function formatDateTime(value: string): string {
  const m = DATE_TIME.exec(value);
  return m ? `${m[3]}/${m[2]}/${m[1]} à ${m[4]}:${m[5]}` : formatDate(value);
}

export function todayForInput(): string {
  const d = new Date();
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

export function nowForInput(): string {
  const d = new Date();
  return `${todayForInput()}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

export function formatRate(rate: number | null): string {
  if (rate === null) return '—';
  return `${rate.toLocaleString('fr-FR', { maximumFractionDigits: 1 })} %`;
}

export function orDash(value: string | null | undefined): string {
  return value && value.trim() !== '' ? value : '—';
}

export function emptyToNull(value: string): string | null {
  const trimmed = value.trim();
  return trimmed === '' ? null : trimmed;
}

export function isWebUrl(value: string | null): value is string {
  return value !== null && /^https?:\/\//i.test(value);
}
