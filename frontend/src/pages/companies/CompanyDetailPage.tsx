import { Link, useParams } from 'react-router';
import { getCompany } from '../../api';
import { ApplicationTable } from '../../components/ApplicationTable';
import { EmptyState, ResourceGate } from '../../components/States';
import { isWebUrl, orDash } from '../../format';
import { useResource } from '../../hooks/useResource';
import type { CompanyDetail } from '../../types';
import { ContactSection } from './ContactSection';

export function CompanyDetailPage() {
  const { id = '' } = useParams();
  const company = useResource(() => getCompany(id), [id]);

  return <ResourceGate resource={company}>{(data) => <CompanyView company={data} />}</ResourceGate>;
}

function CompanyView({ company }: { company: CompanyDetail }) {
  return (
    <>
      <div className="page-header">
        <div>
          <p className="breadcrumb">
            <Link to="/companies">Entreprises</Link>
          </p>
          <h1>{company.name}</h1>
        </div>
        <div className="actions">
          <Link to={`/companies/${company.id}/edit`} className="button">
            Modifier
          </Link>
          <Link to={`/applications/new?companyId=${company.id}`} className="button button-primary">
            Nouvelle candidature
          </Link>
        </div>
      </div>

      <section className="card" aria-labelledby="company-info-title">
        <h2 id="company-info-title">Informations</h2>
        <dl className="details">
          <div>
            <dt>Site web</dt>
            <dd>
              {isWebUrl(company.website) ? (
                <a href={company.website} target="_blank" rel="noopener noreferrer">
                  {company.website}
                </a>
              ) : (
                orDash(company.website)
              )}
            </dd>
          </div>
          <div>
            <dt>Secteur</dt>
            <dd>{orDash(company.sector)}</dd>
          </div>
          <div>
            <dt>Ville</dt>
            <dd>{orDash(company.city)}</dd>
          </div>
          <div className="details-wide">
            <dt>Notes</dt>
            <dd className="multiline">{orDash(company.notes)}</dd>
          </div>
        </dl>
      </section>

      <ContactSection key={company.id} companyId={company.id} initialContacts={company.contacts} />

      <section className="card" aria-labelledby="company-applications-title">
        <h2 id="company-applications-title">Candidatures</h2>
        {company.applications.length === 0 ? (
          <EmptyState>
            <p>Aucune candidature pour cette entreprise.</p>
          </EmptyState>
        ) : (
          <ApplicationTable
            applications={company.applications}
            showCompany={false}
            caption={`Candidatures chez ${company.name}`}
          />
        )}
      </section>
    </>
  );
}
