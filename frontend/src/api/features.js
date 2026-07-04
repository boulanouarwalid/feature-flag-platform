import { apiFetch } from './client';

export function fetchFeatures() {
  return apiFetch('/features');
}

export function createFeature(data) {
  return apiFetch('/features', { method: 'POST', body: JSON.stringify(data) });
}

export function toggleFeature(key, enabled) {
  return apiFetch(`/features/${key}/toggle?enabled=${enabled}`, { method: 'PATCH' });
}

export function deleteFeature(key) {
  return apiFetch(`/features/${key}`, { method: 'DELETE' });
}
