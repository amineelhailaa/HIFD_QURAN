import {useCallback, useEffect, useMemo, useState} from 'react'
import AuthContext from './AuthContext.js'
import LoadingSpinner from '../components/ui/LoadingSpinner.jsx'
import keycloak, {
  getDisplayName,
  getRealmRoles,
  initKeycloak,
  login as keycloakLogin,
  logout as keycloakLogout,
  refreshToken,
  register as keycloakRegister,
} from '../lib/keycloak.js'
import {completeSignupRole as completeSignupRoleRequest, syncCurrentUserProfile} from '../lib/api.js'

let syncedProfileSubject = null
let pendingProfileSyncSubject = null

function readAuthState() {
  return {
    authenticated: Boolean(keycloak.authenticated),
    roles: getRealmRoles(),
    tokenParsed: keycloak.tokenParsed ?? null,
  }
}

function syncProfile() {
  if (!keycloak.authenticated) {
    return
  }

  const subject = keycloak.tokenParsed?.sub
  if (!subject || subject === syncedProfileSubject || subject === pendingProfileSyncSubject) {
    return
  }

  pendingProfileSyncSubject = subject
  syncCurrentUserProfile({displayName: getDisplayName()})
    .then(() => {
      syncedProfileSubject = subject
    })
    .catch(() => {})
    .finally(() => {
      if (pendingProfileSyncSubject === subject) {
        pendingProfileSyncSubject = null
      }
    })
}

function resetProfileSync() {
  syncedProfileSubject = null
  pendingProfileSyncSubject = null
}

export function AuthProvider({children}) {
  const [isReady, setIsReady] = useState(false)
  const [authState, setAuthState] = useState(readAuthState)

  const refreshAuthState = useCallback(() => {
    setAuthState(readAuthState())
  }, [])

  useEffect(() => {
    let isMounted = true

    async function initializeAuth() {
      try {
        await Promise.all([
          initKeycloak(),
          document.fonts?.ready,
        ])
      } catch {
        keycloak.clearToken()
      }

      if (!isMounted) {
        return
      }

      if (keycloak.authenticated) {
        const roles = getRealmRoles()
        const hasSelfServiceRole = roles.includes('STUDENT') || roles.includes('TEACHER')
        if (!hasSelfServiceRole) {
          try {
            await completeSignupRoleRequest()
            await refreshToken()
          } catch (e) {
            console.error('Failed to complete signup role:', e)
          }
        }
      }

      refreshAuthState()
      syncProfile()
      setIsReady(true)
    }

    keycloak.onAuthSuccess = () => {
      refreshAuthState()
      syncProfile()
    }
    keycloak.onAuthLogout = () => {
      resetProfileSync()
      refreshAuthState()
    }
    keycloak.onTokenExpired = () => {
      keycloak.updateToken(30).then(refreshAuthState).catch(() => {
        keycloak.clearToken()
        refreshAuthState()
      })
    }

    initializeAuth()

    return () => {
      isMounted = false
      keycloak.onAuthSuccess = undefined
      keycloak.onAuthLogout = undefined
      keycloak.onTokenExpired = undefined
    }
  }, [refreshAuthState])

  const value = useMemo(() => ({
    isReady,
    authenticated: authState.authenticated,
    roles: authState.roles,
    tokenParsed: authState.tokenParsed,
    hasRole: (role) => authState.roles.includes(role),
    login: keycloakLogin,
    register: keycloakRegister,
    logout: keycloakLogout,
    completeSignupRole: async () => {
      await completeSignupRoleRequest()
      await refreshToken()
      const roles = getRealmRoles()
      refreshAuthState()
      return roles
    },
  }), [authState, isReady, refreshAuthState])

  return (
    <AuthContext.Provider value={value}>
      {isReady ? children : <AuthLoadingScreen />}
    </AuthContext.Provider>
  )
}

function AuthLoadingScreen() {
  return (
    <div className="auth-loading">
      <LoadingSpinner label="Loading authentication" />
    </div>
  )
}
