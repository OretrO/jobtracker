import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import type { LabelCount } from '../types';

interface BarChartCardProps {
  id: string;
  title: string;
  data: LabelCount[];
  horizontal?: boolean;
  tiltedLabels?: boolean;
}

const BAR_COLOR = '#1f6f8b';

export function BarChartCard({ id, title, data, horizontal = false, tiltedLabels = false }: BarChartCardProps) {
  const height = horizontal ? Math.max(160, data.length * 44 + 40) : 300;

  return (
    <section className="card chart-card" aria-labelledby={id}>
      <h2 id={id}>{title}</h2>
      <div className="chart" role="img" aria-label={`Graphique en barres : ${title}`}>
        <ResponsiveContainer width="100%" height={height}>
          <BarChart
            data={data}
            layout={horizontal ? 'vertical' : 'horizontal'}
            margin={{ top: 8, right: 16, bottom: tiltedLabels ? 24 : 8, left: 0 }}
          >
            <CartesianGrid strokeDasharray="3 3" horizontal={!horizontal} vertical={horizontal} />
            {horizontal ? (
              <XAxis type="number" allowDecimals={false} />
            ) : (
              <XAxis
                dataKey="label"
                interval={0}
                tick={{ fontSize: 12 }}
                angle={tiltedLabels ? -35 : 0}
                textAnchor={tiltedLabels ? 'end' : 'middle'}
                height={tiltedLabels ? 60 : 30}
              />
            )}
            {horizontal ? (
              <YAxis type="category" dataKey="label" width={180} tick={{ fontSize: 12 }} />
            ) : (
              <YAxis allowDecimals={false} width={40} />
            )}
            <Tooltip cursor={{ fill: 'rgba(31, 111, 139, 0.08)' }} />
            <Bar dataKey="count" name="Candidatures" fill={BAR_COLOR} radius={horizontal ? [0, 3, 3, 0] : [3, 3, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>
      <details className="chart-data">
        <summary>Voir les données</summary>
        <table>
          <thead>
            <tr>
              <th scope="col">Libellé</th>
              <th scope="col">Candidatures</th>
            </tr>
          </thead>
          <tbody>
            {data.map((row) => (
              <tr key={row.label}>
                <td>{row.label}</td>
                <td>{row.count}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </details>
    </section>
  );
}
