import Keycloak from 'keycloak-js'

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8180',
  realm: import.meta.env.VITE_KEYCLOAK_REALM ?? 'elearning',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID ?? 'elearning-frontend',
})

let initPromise

export function initKeycloak() {
  if (!initPromise) {
    initPromise = keycloak.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      flow: 'standard',
      checkLoginIframe: false,
      silentCheckSsoRedirectUri: window.location.origin + '/silent-check-sso.html',
    })
  }

  return initPromise
}

export async function getKeycloakToken() {
  if (!keycloak.authenticated) {
    return null
  }

  try {
    await keycloak.updateToken(30)
    return keycloak.token ?? null
  } catch (error) {
    keycloak.clearToken()
    throw error
  }
}

export function login() {
  return keycloak.login({
    redirectUri: window.location.href,
  })
}

export function register() {
  return keycloak.register({
    redirectUri: window.location.origin,
  })
}

export function logout() {
  return keycloak.logout({
    redirectUri: window.location.origin,
  })
}

export async function refreshToken() {
  await keycloak.updateToken(-1)
  return keycloak.token ?? null
}

export function getRealmRoles() {
  return keycloak.realmAccess?.roles ?? []
}

export function getDisplayName() {
  const token = keycloak.tokenParsed ?? {}
  const fullName = [token.given_name, token.family_name].filter(Boolean).join(' ')

  return token.name || fullName || token.preferred_username || 'Student'
}

export default keycloak
