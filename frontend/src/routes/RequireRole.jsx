import {Link} from 'react-router-dom'
import Header from '../components/layout/Header.jsx'
import Footer from '../components/layout/Footer.jsx'
import Button from '../components/ui/Button.jsx'
import useAuth from '../auth/useAuth.js'

function RequireRole({children, role}) {
  const {authenticated, hasRole, login, register} = useAuth()

  if (authenticated && hasRole(role)) {
    return children
  }

  return (
    <div className="home plan-page">
      <Header />
      <main>
        <section className="plan-workspace" aria-label="Access required">
          <div className="container plan-workspace__inner">
            <div className="plan-panel">
              <div className="plan-state">
                <span>
                  {authenticated
                    ? 'This page is only available for student accounts.'
                    : 'Sign in with a student account to continue.'}
                </span>
              </div>
              <div className="plan-form__actions">
                {authenticated ? (
                  <Button as={Link} to="/" variant="outline">Back home</Button>
                ) : (
                  <>
                    <Button onClick={login}>Sign In</Button>
                    <Button onClick={register} variant="outline">Sign Up</Button>
                  </>
                )}
              </div>
            </div>
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}

export default RequireRole
