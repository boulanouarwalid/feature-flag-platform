import { apiFetch } from './client';

export function evaluate(featureKey, userId, environment) {
  const params = new URLSearchParams({ userId });
  if (environment) params.set('environment', environment);
  return apiFetch(`/evaluate/${featureKey}?${params}`);
}
