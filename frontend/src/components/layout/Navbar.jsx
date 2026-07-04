import {Link} from 'react-router-dom'

const links = [
  {label: 'How It Works', to: '/#method'},
  {label: 'Features', to: '/#features'},
  {label: 'Quran', to: '/quran'},
  {label: 'About', to: '/#about'},
]

function Navbar({isOpen, onToggle}) {
  return (
    <nav className="navbar" aria-label="Primary navigation">
      <button
        className="navbar__toggle"
        type="button"
        aria-controls="primary-menu"
        aria-expanded={isOpen}
        aria-label="Toggle navigation menu"
        onClick={onToggle}
      >
        <span />
        <span />
        <span />
      </button>
      <ul className={`navbar__links${isOpen ? ' navbar__links--open' : ''}`} id="primary-menu">
        {links.map((link) => (
          <li key={link.to}>
            <Link to={link.to}>{link.label}</Link>
          </li>
        ))}
      </ul>
    </nav>
  )
}

export default Navbar
