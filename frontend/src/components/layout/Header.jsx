import {useState} from 'react'
import Navbar from './Navbar.jsx'
import Button from '../ui/Button.jsx'
import logo from '../../assets/images/logo.png'

function Header() {
  const [isOpen, setIsOpen] = useState(false)

  return (
    <header className="site-header">
      <div className="site-header__inner">
        <a className="brand" href="/" aria-label="Hifd Quran home">
          <img src={logo} alt="Hifd Quran logo" />
          <span>Hifd Quran</span>
        </a>
        <Navbar isOpen={isOpen} onToggle={() => setIsOpen((open) => !open)} />
        <div className="site-header__actions">
          <Button as="a" href="/memorization-plan" variant="primary" size="small">Start Memorizing</Button>
          <Button variant="ghost" size="small">Sign In</Button>
        </div>
      </div>
    </header>
  )
}

export default Header
