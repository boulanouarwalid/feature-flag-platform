import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { fetchFeatures, createFeature, toggleFeature, deleteFeature } from '../api/features';
import { fetchDomains } from '../api/domains';
import { useI18n } from '../i18n';
import { LoadingSpinner } from './LoadingSpinner';
import { ErrorMessage } from './LoadingSpinner';
import StrategyManager from './StrategyManager';

export default function FeatureList() {
  const { t } = useI18n();
  const queryClient = useQueryClient();
  const [showCreate, setShowCreate] = useState(false);
  const [expandedKey, setExpandedKey] = useState(null);

  const { data: features, isLoading, error } = useQuery({
    queryKey: ['features'],
    queryFn: fetchFeatures,
  });

  const toggleMutation = useMutation({
    mutationFn: ({ key, enabled }) => toggleFeature(key, enabled),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['features'] }),
  });

  const deleteMutation = useMutation({
    mutationFn: (key) => deleteFeature(key),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['features'] }),
  });

  if (isLoading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={t('error')} />;

  return (
    <div>
      <div className="page-header">
        <h2>{t('feature.list')}</h2>
        <button className="btn" onClick={() => setShowCreate(true)}>
          + {t('feature.create')}
        </button>
      </div>

      {showCreate && (
        <FeatureCreateForm onDone={() => { setShowCreate(false); queryClient.invalidateQueries({ queryKey: ['features'] }); }} />
      )}

      {(!features || features.length === 0) ? (
        <p className="empty">{t('feature.noFeatures')}</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>{t('feature.key')}</th>
              <th>{t('feature.domain')}</th>
              <th>{t('feature.enabled')}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {features.map((f) => (
              <tr key={f.id}>
                <td>
                  <button className="link-btn" onClick={() => setExpandedKey(expandedKey === f.key ? null : f.key)}>
                    {f.key}
                  </button>
                </td>
                <td>{f.domainName || '-'}</td>
                <td>
                  <span className={`badge ${f.enabled ? 'badge-on' : 'badge-off'}`}>
                    {f.enabled ? t('feature.enabled') : t('feature.disabled')}
                  </span>
                </td>
                <td className="actions">
                  <button className="btn btn-sm" onClick={() => toggleMutation.mutate({ key: f.key, enabled: !f.enabled })}>
                    {t('feature.toggle')}
                  </button>
                  <button className="btn btn-sm btn-danger" onClick={() => deleteMutation.mutate(f.key)}>
                    {t('feature.delete')}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {expandedKey && <StrategyManager featureKey={expandedKey} />}
    </div>
  );
}

function FeatureCreateForm({ onDone }) {
  const { t } = useI18n();
  const queryClient = useQueryClient();
  const [key, setKey] = useState('');
  const [domainId, setDomainId] = useState('');
  const [description, setDescription] = useState('');

  const { data: domains } = useQuery({
    queryKey: ['domains'],
    queryFn: fetchDomains,
  });

  const mutation = useMutation({
    mutationFn: createFeature,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['features'] });
      onDone();
    },
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    mutation.mutate({ key, domainId: Number(domainId), description });
  };

  return (
    <form className="card form" onSubmit={handleSubmit}>
      <h3>{t('feature.createTitle')}</h3>
      <label>{t('feature.keyLabel')}
        <input value={key} onChange={(e) => setKey(e.target.value)} required />
      </label>
      <label>{t('feature.domainLabel')}
        <select value={domainId} onChange={(e) => setDomainId(e.target.value)} required>
          <option value="">--</option>
          {domains?.map((d) => (
            <option key={d.id} value={d.id}>{d.name}</option>
          ))}
        </select>
      </label>
      <label>{t('feature.descriptionLabel')}
        <input value={description} onChange={(e) => setDescription(e.target.value)} />
      </label>
      <div className="form-actions">
        <button type="submit" className="btn" disabled={mutation.isPending}>
          {t('feature.createBtn')}
        </button>
        <button type="button" className="btn btn-outline" onClick={onDone}>
          {t('feature.cancelBtn')}
        </button>
      </div>
    </form>
  );
}
