const links = [
  {label: 'How It Works', href: '#method'},
  {label: 'Features', href: '#features'},
  {label: 'Quran', href: '#quran'},
  {label: 'About', href: '#about'},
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
          <li key={link.href}>
            <a href={link.href}>{link.label}</a>
          </li>
        ))}
      </ul>
    </nav>
  )
}

export default Navbar
