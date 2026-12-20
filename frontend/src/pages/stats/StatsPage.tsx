import { getStats } from '../../api';
import { BarChartCard } from '../../components/BarChartCard';
import { EmptyState, ResourceGate } from '../../components/States';
import { formatRate } from '../../format';
import { useResource } from '../../hooks/useResource';
import type { StatsView } from '../../types';

export function StatsPage() {
  const stats = useResource(getStats, []);

  return (
    <>
      <div className="page-header">
        <h1>Statistiques</h1>
      </div>
      <ResourceGate resource={stats}>
        {(data) =>
          data.total === 0 ? (
            <EmptyState>
              <p>Pas encore de données.</p>
            </EmptyState>
          ) : (
            <StatsContent stats={data} />
          )
        }
      </ResourceGate>
    </>
  );
}

function StatsContent({ stats }: { stats: StatsView }) {
  return (
    <>
      <dl className="key-figures">
        <div className="card key-figure">
          <dt>Candidatures</dt>
          <dd>{stats.total}</dd>
        </div>
        <div className="card key-figure">
          <dt>Taux de réponse</dt>
          <dd>{formatRate(stats.responseRate)}</dd>
        </div>
        <div className="card key-figure">
          <dt>Taux d'entretien</dt>
          <dd>{formatRate(stats.interviewRate)}</dd>
        </div>
      </dl>
      <p className="muted">Taux calculés sur les candidatures envoyées (tous statuts sauf « À postuler »).</p>
      <div className="chart-grid">
        <BarChartCard id="chart-status" title="Candidatures par statut" data={stats.byStatus} tiltedLabels />
        <BarChartCard id="chart-month" title="Candidatures par mois (12 derniers mois)" data={stats.byMonth} tiltedLabels />
        <BarChartCard id="chart-source" title="Répartition par source" data={stats.bySource} horizontal />
      </div>
    </>
  );
}
