import {useEffect, useState} from 'react'
import {useNavigate} from 'react-router-dom'
import Footer from '../components/layout/Footer.jsx'
import Header from '../components/layout/Header.jsx'
import Button from '../components/ui/Button.jsx'
import useAuth from '../auth/useAuth.js'

function SignupCompletePage() {
  const {authenticated, hasRole, login, completeSignupRole} = useAuth()
  const navigate = useNavigate()
  const [status, setStatus] = useState('Completing signup...')
  const [error, setError] = useState('')

  useEffect(() => {
    let isMounted = true

    async function completeSignup() {
      if (!authenticated) {
        setStatus('Sign in to finish account setup.')
        return
      }

      if (hasRole('STUDENT')) {
        navigate('/start-memorizing', {replace: true})
        return
      }

      if (hasRole('TEACHER')) {
        navigate('/', {replace: true})
        return
      }

      try {
        const roles = await completeSignupRole()

        if (!isMounted) {
          return
        }

        navigate(roles.includes('STUDENT') ? '/start-memorizing' : '/', {replace: true})
      } catch (requestError) {
        if (!isMounted) {
          return
        }

        setError(requestError.message)
        setStatus('')
      }
    }

    completeSignup()

    return () => {
      isMounted = false
    }
  }, [authenticated, completeSignupRole, hasRole, navigate])

  return (
    <div className="home plan-page">
      <Header />
      <main>
        <section className="plan-workspace" aria-label="Signup complete">
          <div className="container plan-workspace__inner">
            <div className="plan-panel">
              <div className="plan-state">
                <span>{error || status}</span>
              </div>
              <div className="plan-form__actions">
                {!authenticated && <Button onClick={login}>Sign In</Button>}
              </div>
            </div>
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}

export default SignupCompletePage
