import { apiFetch } from './client';

export function fetchStrategies(featureKey) {
  return apiFetch(`/features/${featureKey}/strategies`);
}

export function addStrategy(featureKey, data) {
  return apiFetch(`/features/${featureKey}/strategies`, {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export function deleteStrategy(featureKey, id) {
  return apiFetch(`/features/${featureKey}/strategies/${id}`, { method: 'DELETE' });
}
