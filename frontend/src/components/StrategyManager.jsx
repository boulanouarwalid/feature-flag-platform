import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { fetchStrategies, addStrategy, deleteStrategy } from '../api/strategies';
import { useI18n } from '../i18n';
import { LoadingSpinner } from './LoadingSpinner';
import { ErrorMessage } from './LoadingSpinner';

export default function StrategyManager({ featureKey }) {
  const { t, lang } = useI18n();
  const queryClient = useQueryClient();
  const [type, setType] = useState('PERCENTAGE');
  const [configValue, setConfigValue] = useState('');

  const { data: strategies, isLoading, error } = useQuery({
    queryKey: ['strategies', featureKey],
    queryFn: () => fetchStrategies(featureKey),
  });

  const addMutation = useMutation({
    mutationFn: (data) => addStrategy(featureKey, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['strategies', featureKey] });
      setConfigValue('');
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => deleteStrategy(featureKey, id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['strategies', featureKey] }),
  });

  const handleAdd = (e) => {
    e.preventDefault();
    let config;
    if (type === 'PERCENTAGE') {
      config = JSON.stringify({ percentage: Number(configValue) });
    } else if (type === 'ALLOWLIST') {
      config = JSON.stringify({ userIds: configValue.split(',').map((s) => s.trim()).filter(Boolean) });
    } else if (type === 'ENVIRONMENT') {
      config = JSON.stringify({ environments: configValue.split(',').map((s) => s.trim()).filter(Boolean) });
    }
    addMutation.mutate({ type, config, active: true });
  };

  const renderConfigInput = () => {
    if (type === 'PERCENTAGE') {
      return (
        <div>
          <label>{t('strategy.percentageLabel')}</label>
          <input
            type="range"
            min="0"
            max="100"
            value={configValue}
            onChange={(e) => setConfigValue(e.target.value)}
          />
          <span className="range-val">{configValue || '0'}%</span>
        </div>
      );
    }
    if (type === 'ALLOWLIST') {
      return (
        <label>
          {t('strategy.allowlistLabel')}
          <input value={configValue} onChange={(e) => setConfigValue(e.target.value)} placeholder="user1,user2,user3" />
        </label>
      );
    }
    if (type === 'ENVIRONMENT') {
      return (
        <label>
          {t('strategy.environmentLabel')}
          <input value={configValue} onChange={(e) => setConfigValue(e.target.value)} placeholder="staging,production" />
        </label>
      );
    }
    return null;
  };

  return (
    <div className="card">
      <h3>{t('strategy.title')} — {featureKey}</h3>

      {isLoading && <LoadingSpinner />}
      {error && <ErrorMessage message={t('error')} />}

      {strategies && strategies.length === 0 && (
        <p className="empty">{t('strategy.noStrategies')}</p>
      )}

      {strategies && strategies.length > 0 && (
        <table className="table">
          <thead>
            <tr>
              <th>{t('strategy.type')}</th>
              <th>{t('strategy.config')}</th>
              <th>{t('strategy.active')}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {strategies.map((s) => (
              <tr key={s.id}>
                <td>{s.type}</td>
                <td><code>{s.config}</code></td>
                <td>{s.active ? 'Yes' : 'No'}</td>
                <td>
                  <button className="btn btn-sm btn-danger" onClick={() => deleteMutation.mutate(s.id)}>
                    {t('strategy.remove')}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <form className="form add-strategy-form" onSubmit={handleAdd}>
        <label>
          {t('strategy.type')}
          <select value={type} onChange={(e) => { setType(e.target.value); setConfigValue(''); }}>
            <option value="PERCENTAGE">{t('strategy.percentage')}</option>
            <option value="ALLOWLIST">{t('strategy.allowlist')}</option>
            <option value="ENVIRONMENT">{t('strategy.environment')}</option>
          </select>
        </label>
        {renderConfigInput()}
        <button type="submit" className="btn" disabled={addMutation.isPending}>
          {t('strategy.addBtn')}
        </button>
      </form>
    </div>
  );
}
