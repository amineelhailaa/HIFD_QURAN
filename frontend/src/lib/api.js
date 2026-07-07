import {getKeycloakToken} from './keycloak.js'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

function buildApiUrl(path) {
  if (!path.startsWith('/api/') || path.startsWith('//')) {
    throw new Error('API requests must use relative paths.')
  }

  return new URL(path, API_BASE_URL).toString()
}

async function request(path, options = {}) {
  const shouldAttachToken = options.auth !== false
  const token = shouldAttachToken ? await getKeycloakToken() : null
  const headers = new Headers(options.headers)
  const fetchOptions = {...options}
  delete fetchOptions.auth

  if (!headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json')
  }

  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  let response

  try {
    response = await fetch(buildApiUrl(path), {
      ...fetchOptions,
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
  return request('/api/v1/quran/reciters', {auth: false})
}

export function listSurahs({page = 0, size = 114} = {}) {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
  })

  return request(`/api/v1/quran/surahs?${params.toString()}`, {auth: false})
}

export function getSurahDetails(surahRank, {page = 0, size = 12} = {}) {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
  })

  return request(`/api/v1/quran/surahs/${surahRank}?${params.toString()}`, {auth: false})
}

export function getAyahAudio(ayahId) {
  return request(`/api/v1/quran/ayahs/${ayahId}/audio`, {auth: false})
}

export function getReciterAyahAudio(reciterId, ayahId) {
  return request(`/api/v1/quran/reciters/${reciterId}/ayahs/${ayahId}/audio`, {auth: false})
}

export function syncCurrentUserProfile(profile) {
  return request('/api/v1/identity/me/sync', {
    method: 'POST',
    body: JSON.stringify(profile),
  })
}

export function completeSignupRole() {
  return request('/api/v1/identity/me/signup-role', {
    method: 'POST',
  })
}

export function getMemorizationDashboard() {
  return request('/api/v1/memorization/dashboard')
}

export function getMemorizationPrediction(planId) {
  return request(`/api/v1/memorization/plans/${planId}/prediction`)
}

export function createMemorizationPlan(plan) {
  return request('/api/v1/memorization/plans', {
    method: 'POST',
    body: JSON.stringify(plan),
  })
}

export function updateMemorizationPlanSettings(planId, settings) {
  return request(`/api/v1/memorization/plans/${planId}/settings`, {
    method: 'PATCH',
    body: JSON.stringify(settings),
  })
}

export function listMemorizationPlans() {
  return request('/api/v1/memorization/plans')
}

export function resetMemorizationPlan(planId) {
  return request(`/api/v1/memorization/plans/${planId}/reset`, {
    method: 'POST',
  })
}

export function archiveMemorizationPlan(planId) {
  return request(`/api/v1/memorization/plans/${planId}/archive`, {
    method: 'POST',
  })
}

export function startNextSession(planId) {
  return request(`/api/v1/memorization/plans/${planId}/sessions/next`, {
    method: 'POST',
  })
}

export function getMemorizationSession(sessionId) {
  return request(`/api/v1/memorization/sessions/${sessionId}`)
}

export function advanceSessionBlockPhase(sessionId, blockId, targetPhase) {
  return request(`/api/v1/memorization/sessions/${sessionId}/blocks/${blockId}/phase`, {
    method: 'PATCH',
    body: JSON.stringify({targetPhase}),
  })
}

export function completeMemorizationSession(sessionId) {
  return request(`/api/v1/memorization/sessions/${sessionId}/complete`, {
    method: 'POST',
  })
}
