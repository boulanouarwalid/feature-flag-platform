import { useQuery } from '@tanstack/react-query';
import { fetchDashboard } from '../api/dashboard';
import { useI18n } from '../i18n';
import { LoadingSpinner } from './LoadingSpinner';
import { ErrorMessage } from './LoadingSpinner';
import { PieChart, Pie, Cell, Tooltip, Legend, ResponsiveContainer } from 'recharts';

const COLORS = ['#4f46e5', '#0ea5e9', '#f59e0b', '#ef4444', '#22c55e'];

export default function Dashboard() {
  const { t } = useI18n();
  const { data, isLoading, error, refetch } = useQuery({
    queryKey: ['dashboard'],
    queryFn: fetchDashboard,
  });

  if (isLoading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={t('error')} onRetry={refetch} />;

  const pieData = data.strategiesByType
    ? Object.entries(data.strategiesByType).map(([name, value]) => ({ name, value }))
    : [];

  return (
    <div>
      <h2>{t('dashboard.title')}</h2>

      <div className="kpi-grid">
        <div className="kpi-card">
          <span className="kpi-value">{data.totalFeatures ?? '-'}</span>
          <span className="kpi-label">{t('dashboard.totalFeatures')}</span>
        </div>
        <div className="kpi-card kpi-green">
          <span className="kpi-value">{data.enabledFeatures ?? '-'}</span>
          <span className="kpi-label">{t('dashboard.enabledFeatures')}</span>
        </div>
        <div className="kpi-card kpi-red">
          <span className="kpi-value">{data.disabledFeatures ?? '-'}</span>
          <span className="kpi-label">{t('dashboard.disabledFeatures')}</span>
        </div>
        <div className="kpi-card">
          <span className="kpi-value">{data.totalStrategies ?? '-'}</span>
          <span className="kpi-label">{t('dashboard.totalStrategies')}</span>
        </div>
      </div>

      {pieData.length > 0 && (
        <div className="card chart-container">
          <h3>{t('dashboard.strategiesByType')}</h3>
          <ResponsiveContainer width="100%" height={300}>
            <PieChart>
              <Pie
                data={pieData}
                dataKey="value"
                nameKey="name"
                cx="50%"
                cy="50%"
                outerRadius={100}
                label
              >
                {pieData.map((_, i) => (
                  <Cell key={i} fill={COLORS[i % COLORS.length]} />
                ))}
              </Pie>
              <Tooltip />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        </div>
      )}
    </div>
  );
}
