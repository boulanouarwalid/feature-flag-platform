import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { evaluate } from '../api/evaluation';
import { useI18n } from '../i18n';

export default function EvaluateWidget() {
  const { t } = useI18n();
  const [featureKey, setFeatureKey] = useState('');
  const [userId, setUserId] = useState('');
  const [environment, setEnvironment] = useState('');

  const mutation = useMutation({
    mutationFn: () => evaluate(featureKey, userId, environment),
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    mutation.mutate();
  };

  return (
    <div className="card">
      <h2>{t('evaluate.title')}</h2>
      <form className="form" onSubmit={handleSubmit}>
        <label>
          {t('evaluate.featureKey')}
          <input value={featureKey} onChange={(e) => setFeatureKey(e.target.value)} required />
        </label>
        <label>
          {t('evaluate.userId')}
          <input value={userId} onChange={(e) => setUserId(e.target.value)} required />
        </label>
        <label>
          {t('evaluate.environment')}
          <input value={environment} onChange={(e) => setEnvironment(e.target.value)} />
        </label>
        <button type="submit" className="btn" disabled={mutation.isPending}>
          {t('evaluate.btn')}
        </button>
      </form>

      {mutation.isPending && <p>{t('loading')}</p>}

      {mutation.isError && (
        <div className="error-box">
          <p>{t('error')}: {mutation.error.message}</p>
        </div>
      )}

      {mutation.isSuccess && (
        <div className={`result-box ${mutation.data.enabled ? 'result-on' : 'result-off'}`}>
          <span className="result-label">{t('evaluate.result')}:</span>
          <span className="result-value">
            {mutation.data.enabled ? t('evaluate.on') : t('evaluate.off')}
          </span>
        </div>
      )}
    </div>
  );
}
