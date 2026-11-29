let session = JSON.parse(sessionStorage.getItem('pulse-session') || 'null');
let refreshInFlight;

export function setSession(value) {
  session = value;
  if (value) sessionStorage.setItem('pulse-session', JSON.stringify(value));
  else sessionStorage.removeItem('pulse-session');
}

export function hasSession() {
  return Boolean(session);
}

async function request(path, method, data, token) {
  const response = await fetch('/api/v1' + path, {
    method,
    headers: {
      ...(token && { Authorization: 'Bearer ' + token }),
      ...(data !== undefined && { 'Content-Type': 'application/json' }),
    },
    body: data === undefined ? undefined : JSON.stringify(data),
  });
  if (response.status === 204) return undefined;
  const payload = await response.json().catch(() => null);
  if (!response.ok) {
    const retry = response.headers.get('Retry-After');
    const error = new Error(retry ? `Rate limit reached. Retry in ${retry} seconds.`
      : payload?.detail || payload?.message || payload?.title || `Request failed (${response.status}).`);
    error.status = response.status;
    throw error;
  }
  return payload;
}

export async function api(path, method = 'GET', data) {
  const attempted = session;
  try {
    return await request(path, method, data, attempted?.accessToken);
  } catch (error) {
    if (error.status !== 401 || !attempted || path === '/auth/login') throw error;
    if (session === attempted) {
      refreshInFlight ??= request('/auth/refresh', 'POST', { refreshToken: attempted.refreshToken })
        .then((next) => { if (session === attempted) setSession(next); })
        .catch((failure) => {
          if (failure.status === 401 && session === attempted) {
            setSession(null);
            window.dispatchEvent(new Event('pulse-session-ended'));
          }
          throw failure;
        })
        .finally(() => { refreshInFlight = undefined; });
      await refreshInFlight;
    }
    if (!session) throw error;
    return request(path, method, data, session.accessToken);
  }
}

export async function logout() {
  const previous = session;
  setSession(null);
  if (previous) await request('/auth/logout', 'POST', { refreshToken: previous.refreshToken });
}

export function monitorPath(monitor) {
  return `/applications/${monitor.applicationId}/monitors/${monitor.id}`;
}
