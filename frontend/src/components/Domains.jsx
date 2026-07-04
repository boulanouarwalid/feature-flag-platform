import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { fetchDomains, createDomain } from '../api/domains';
import { useI18n } from '../i18n';
import { LoadingSpinner, ErrorMessage } from './LoadingSpinner';

export default function Domains() {
  const { t } = useI18n();
  const queryClient = useQueryClient();
  const [showCreate, setShowCreate] = useState(false);

  const { data: domains, isLoading, error } = useQuery({
    queryKey: ['domains'],
    queryFn: fetchDomains,
  });

  if (isLoading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={t('error')} />;

  return (
    <div>
      <div className="page-header">
        <h2>{t('domain.list')}</h2>
        <button className="btn" onClick={() => setShowCreate(true)}>
          + {t('domain.create')}
        </button>
      </div>

      {showCreate && (
        <DomainCreateForm onDone={() => { setShowCreate(false); queryClient.invalidateQueries({ queryKey: ['domains'] }); }} />
      )}

      {(!domains || domains.length === 0) ? (
        <p className="empty">{t('domain.noDomains')}</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>{t('domain.name')}</th>
              <th>{t('domain.description')}</th>
            </tr>
          </thead>
          <tbody>
            {domains.map((d) => (
              <tr key={d.id}>
                <td>{d.name}</td>
                <td>{d.description || '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

function DomainCreateForm({ onDone }) {
  const { t } = useI18n();
  const queryClient = useQueryClient();
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');

  const mutation = useMutation({
    mutationFn: createDomain,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['domains'] });
      onDone();
    },
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    mutation.mutate({ name, description });
  };

  return (
    <form className="card form" onSubmit={handleSubmit}>
      <h3>{t('domain.createTitle')}</h3>
      <label>{t('domain.nameLabel')}
        <input value={name} onChange={(e) => setName(e.target.value)} required />
      </label>
      <label>{t('domain.descriptionLabel')}
        <input value={description} onChange={(e) => setDescription(e.target.value)} />
      </label>
      <div className="form-actions">
        <button type="submit" className="btn" disabled={mutation.isPending}>
          {t('domain.createBtn')}
        </button>
        <button type="button" className="btn btn-outline" onClick={onDone}>
          {t('feature.cancelBtn')}
        </button>
      </div>
    </form>
  );
}
