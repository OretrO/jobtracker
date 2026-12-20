import { useState } from 'react';
import { Link } from 'react-router';
import { listCompanies } from '../../api';
import { EmptyState, ResourceGate } from '../../components/States';
import { orDash } from '../../format';
import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import { useResource } from '../../hooks/useResource';
import type { CompanySummary } from '../../types';

export function CompanyListPage() {
  const [query, setQuery] = useState('');
  const search = useDebouncedValue(query.trim(), 300);
  const companies = useResource(() => listCompanies(search || undefined), [search]);

  return (
    <>
      <div className="page-header">
        <h1>Entreprises</h1>
        <Link to="/companies/new" className="button button-primary">
          Nouvelle entreprise
        </Link>
      </div>
      <div className="toolbar" role="search">
        <div className="field field-inline">
          <label htmlFor="company-search">Rechercher par nom</label>
          <input
            id="company-search"
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Ex. Société Générale"
            autoComplete="off"
          />
        </div>
      </div>
      <ResourceGate resource={companies}>
        {(list) =>
          list.length === 0 ? (
            <EmptyState>
              {search ? (
                <p>Aucune entreprise ne correspond à « {search} ».</p>
              ) : (
                <>
                  <p>Aucune entreprise pour l'instant.</p>
                  <Link to="/companies/new">Ajouter une première entreprise</Link>
                </>
              )}
            </EmptyState>
          ) : (
            <CompanyTable companies={list} />
          )
        }
      </ResourceGate>
    </>
  );
}

function CompanyTable({ companies }: { companies: CompanySummary[] }) {
  return (
    <div className="table-wrapper">
      <table>
        <caption className="visually-hidden">Liste des entreprises</caption>
        <thead>
          <tr>
            <th scope="col">Nom</th>
            <th scope="col">Secteur</th>
            <th scope="col">Ville</th>
            <th scope="col" className="numeric">Contacts</th>
            <th scope="col" className="numeric">Candidatures</th>
          </tr>
        </thead>
        <tbody>
          {companies.map((company) => (
            <tr key={company.id}>
              <td>
                <Link to={`/companies/${company.id}`}>{company.name}</Link>
              </td>
              <td>{orDash(company.sector)}</td>
              <td>{orDash(company.city)}</td>
              <td className="numeric">{company.contactCount}</td>
              <td className="numeric">{company.applicationCount}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
