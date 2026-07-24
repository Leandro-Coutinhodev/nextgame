/**
 * Helper de autenticação compartilhado por todas as telas.
 * Envolve fetch() e tenta renovar o access token automaticamente
 * quando a API responde 401, evitando deslogar o usuário por
 * um token expirado no meio da sessão.
 */
const NG_API = '/api';

async function ngAuthFetch(url, options = {}) {
  const token = localStorage.getItem('ng_token');
  const headers = { ...(options.headers || {}) };
  if (token) headers['Authorization'] = 'Bearer ' + token;

  let res = await fetch(url, { ...options, headers, credentials: 'include' });

  if (res.status === 401) {
    const refreshed = await ngTryRefresh();
    if (refreshed) {
      headers['Authorization'] = 'Bearer ' + localStorage.getItem('ng_token');
      res = await fetch(url, { ...options, headers, credentials: 'include' });
    }
  }

  return res;
}

async function ngTryRefresh() {
  try {
    const res = await fetch(`${NG_API}/auth/refresh`, {
      method: 'POST',
      credentials: 'include',
    });
    if (!res.ok) return false;
    const data = await res.json();
    localStorage.setItem('ng_token', data.accessToken);
    localStorage.setItem('ng_user', JSON.stringify(data.user));
    return true;
  } catch {
    return false;
  }
}
