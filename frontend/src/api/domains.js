import { apiFetch } from './client';

export function fetchDomains() {
  return apiFetch('/domains');
}

export function createDomain(data) {
  return apiFetch('/domains', {
    method: 'POST',
    body: JSON.stringify(data),
  });
}
