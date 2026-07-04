import { apiFetch } from './client';

export function fetchFeatures() {
  return apiFetch('/features');
}

export function createFeature(data) {
  return apiFetch('/features', { method: 'POST', body: JSON.stringify(data) });
}

export function toggleFeature(id) {
  return apiFetch(`/features/${id}/toggle`, { method: 'PATCH' });
}

export function deleteFeature(id) {
  return apiFetch(`/features/${id}`, { method: 'DELETE' });
}
