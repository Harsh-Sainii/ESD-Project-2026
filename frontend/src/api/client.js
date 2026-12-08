// Small fetch wrapper used by every page.
// - sends the session cookie (credentials: 'include')
// - adds the CSRF header on state-changing requests
// - turns any non-2xx response into an ApiError carrying the backend's message

export const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080'

export class ApiError extends Error {
  constructor(status, message) {
    super(message)
    this.status = status
  }
}

function readCookie(name) {
  const match = document.cookie.split('; ').find((c) => c.startsWith(name + '='))
  return match ? decodeURIComponent(match.split('=')[1]) : null
}

async function request(method, path, params) {
  const url = new URL(path, window.location.origin)
  if (params) {
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') url.searchParams.set(key, value)
    })
  }

  const headers = { Accept: 'application/json' }
  if (method !== 'GET') {
    const token = readCookie('XSRF-TOKEN')
    if (token) headers['X-XSRF-TOKEN'] = token
  }

  let response
  try {
    response = await fetch(url, { method, headers, credentials: 'include' })
  } catch {
    throw new ApiError(0, 'Cannot reach the server. Is the backend running?')
  }

  if (!response.ok) {
    let message = `Request failed (${response.status})`
    try {
      const body = await response.json()
      if (body?.message) message = body.message
    } catch {
      /* body was not JSON (e.g. proxy error page) */
      if (response.status === 502 || response.status === 504) {
        message = 'Cannot reach the server. Is the backend running?'
      }
    }
    throw new ApiError(response.status, message)
  }

  const text = await response.text()
  return text ? JSON.parse(text) : null
}

export const api = {
  me: () => request('GET', '/api/me'),
  logout: () => request('POST', '/api/logout'),

  // admin
  domains: () => request('GET', '/api/admin/domains'),
  specialisations: () => request('GET', '/api/admin/specialisations'),
  report: (filters) => request('GET', '/api/admin/students/specialisations', filters),
  studentDetail: (studentId) => request('GET', `/api/admin/students/${studentId}/specialisation`),
  computeAndSave: () => request('POST', '/api/admin/students/specialisations/compute'),

  // student
  mySpecialisation: () => request('GET', '/api/student/specialisation'),
}
