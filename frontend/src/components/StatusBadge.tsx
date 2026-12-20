import type { ApplicationStatus } from '../types';

export function StatusBadge({ status, label }: { status: ApplicationStatus; label: string }) {
  return <span className={`badge badge-${status.toLowerCase().replace('_', '-')}`}>{label}</span>;
}

export function FollowUpTag() {
  return <span className="tag tag-warning">À relancer</span>;
}
