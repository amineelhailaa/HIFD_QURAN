const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

const TOKEN_KEYS = [
  'access_token',
  'accessToken',
  'token',
  'jwt',
  'keycloak-token',
]

function readAuthToken() {
  if (typeof window === 'undefined') {
    return null
  }

  for (const key of TOKEN_KEYS) {
    const value = window.localStorage.getItem(key) ?? window.sessionStorage.getItem(key)
    if (value) {
      return value.replace(/^Bearer\s+/i, '')
    }
  }

  return null
}

async function request(path, options = {}) {
  const token = readAuthToken()
  const headers = new Headers(options.headers)

  if (!headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json')
  }

  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  let response

  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers,
    })
  } catch (networkError) {
    const error = new Error('Backend is not reachable. Start the API server and try again.')
    error.cause = networkError
    throw error
  }

  if (response.status === 204) {
    return null
  }

  const contentType = response.headers.get('content-type') ?? ''
  const payload = contentType.includes('application/json') ? await response.json() : null

  if (!response.ok) {
    const message = payload?.message ?? `Request failed with status ${response.status}`
    const error = new Error(message)
    error.status = response.status
    error.payload = payload
    throw error
  }

  return payload
}

export function listReciters() {
  return request('/api/v1/quran/reciters')
}

export function getMemorizationDashboard() {
  return request('/api/v1/memorization/dashboard')
}

export function createMemorizationPlan(plan) {
  return request('/api/v1/memorization/plans', {
    method: 'POST',
    body: JSON.stringify(plan),
  })
}

export function startNextSession(planId) {
  return request(`/api/v1/memorization/plans/${planId}/sessions/next`, {
    method: 'POST',
  })
}
