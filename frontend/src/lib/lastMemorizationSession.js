const LAST_SESSION_KEY_PREFIX = 'hifd-quran:last-session:'

export function getLastMemorizationSession(planId) {
  const storage = getStorage()

  if (!planId || !storage) {
    return null
  }

  try {
    const value = storage.getItem(getKey(planId))
    return value ? JSON.parse(value) : null
  } catch {
    storage.removeItem(getKey(planId))
    return null
  }
}

export function saveLastMemorizationSession(session, completedAt = new Date().toISOString()) {
  const storage = getStorage()

  if (!session?.planId || !storage) {
    return
  }

  const completedSession = {
    ...session,
    completedAt,
    status: 'FINISHED',
  }

  try {
    storage.setItem(getKey(session.planId), JSON.stringify(completedSession))
  } catch {
    storage.removeItem(getKey(session.planId))
  }
}

export function clearLastMemorizationSession(planId) {
  const storage = getStorage()

  if (!planId || !storage) {
    return
  }

  storage.removeItem(getKey(planId))
}

function getKey(planId) {
  return `${LAST_SESSION_KEY_PREFIX}${planId}`
}

function getStorage() {
  try {
    return typeof window === 'undefined' ? null : window.localStorage
  } catch {
    return null
  }
}
