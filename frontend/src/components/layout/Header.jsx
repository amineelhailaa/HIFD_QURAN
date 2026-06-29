import {useState} from 'react'
import {Link} from 'react-router-dom'
import Navbar from './Navbar.jsx'
import Button from '../ui/Button.jsx'
import logo from '../../assets/images/logo.png'
import useAuth from '../../auth/useAuth.js'

function Header() {
  const [isOpen, setIsOpen] = useState(false)
  const {authenticated, hasRole, login, logout, register} = useAuth()
  const canStartMemorizing = authenticated && hasRole('STUDENT')

  return (
    <header className="site-header">
      <div className="site-header__inner">
        <Link className="brand" to="/" aria-label="Hifd Quran home">
          <img src={logo} alt="Hifd Quran logo" />
          <span>Hifd Quran</span>
        </Link>
        <Navbar isOpen={isOpen} onToggle={() => setIsOpen((open) => !open)} />
        <div className="site-header__actions">
          {canStartMemorizing && (
            <Button as={Link} to="/start-memorizing" variant="primary" size="small">Start Memorizing</Button>
          )}
          {!authenticated && (
            <Button onClick={register} variant="outline" size="small">Sign Up</Button>
          )}
          <Button onClick={authenticated ? logout : login} variant="ghost" size="small">
            {authenticated ? 'Sign Out' : 'Sign In'}
          </Button>
        </div>
      </div>
    </header>
  )
}

export default Header
