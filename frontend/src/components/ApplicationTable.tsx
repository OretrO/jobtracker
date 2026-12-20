import { Link } from 'react-router';
import { formatDate } from '../format';
import type { ApplicationSummary } from '../types';
import { FollowUpTag, StatusBadge } from './StatusBadge';

interface ApplicationTableProps {
  applications: ApplicationSummary[];
  showCompany?: boolean;
  caption: string;
}

export function ApplicationTable({ applications, showCompany = true, caption }: ApplicationTableProps) {
  return (
    <div className="table-wrapper">
      <table>
        <caption className="visually-hidden">{caption}</caption>
        <thead>
          <tr>
            <th scope="col">Poste</th>
            {showCompany && <th scope="col">Entreprise</th>}
            <th scope="col">Type</th>
            <th scope="col">Statut</th>
            <th scope="col">Candidature</th>
            <th scope="col">Source</th>
          </tr>
        </thead>
        <tbody>
          {applications.map((app) => (
            <tr key={app.id}>
              <td>
                <Link to={`/applications/${app.id}`}>{app.position}</Link>
                {app.followUpDue && (
                  <>
                    {' '}
                    <FollowUpTag />
                  </>
                )}
              </td>
              {showCompany && (
                <td>
                  <Link to={`/companies/${app.companyId}`}>{app.companyName}</Link>
                </td>
              )}
              <td>{app.typeLabel}</td>
              <td>
                <StatusBadge status={app.status} label={app.statusLabel} />
              </td>
              <td>{formatDate(app.appliedOn)}</td>
              <td>{app.sourceLabel}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
