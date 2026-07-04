import {Link} from 'react-router-dom'
import Button from '../ui/Button.jsx'
import {icons} from '../../assets/icons/index.js'
import logo from '../../assets/images/logo.png'

const footerGroups = [
  {
    heading: 'Quran',
    items: [
      {label: 'Browse Surahs', to: '/quran'},
      {label: 'Juz View', to: '/quran'},
      {label: 'Search Ayat', to: '/quran'},
      {label: 'Recitations', to: '/quran'},
    ],
  },
  {
    heading: 'Method',
    items: [
      {label: 'How It Works', to: '/'},
      {label: 'Learning Setup', to: '/'},
      {label: 'Progress Tracking', to: '/'},
      {label: 'Reciter Library', to: '/'},
    ],
  },
  {
    heading: 'Company',
    items: [
      {label: 'About', to: '/'},
      {label: 'Privacy', to: '/'},
      {label: 'Terms', to: '/'},
      {label: 'Contact', to: '/'},
    ],
  },
]

function Footer() {
  return (
    <footer className="site-footer" id="about">
      <div className="container site-footer__inner">
        <div className="site-footer__top">
          <div className="site-footer__brand">
            <Link className="brand brand--footer" to="/">
              <img src={logo} alt="Hifd Quran logo" />
              <span>Hifd Quran</span>
            </Link>
            <p>
              An antique manuscript brought to life — your companion on the path
              of Quran memorization.
            </p>
          </div>
          {footerGroups.map(({heading, items}) => (
            <div className="site-footer__group" key={heading}>
              <h2>{heading}</h2>
              <ul>
                {items.map((item) => (
                  <li key={item.label}><Link to={item.to}>{item.label}</Link></li>
                ))}
              </ul>
            </div>
          ))}
        </div>
        <div className="site-footer__bottom">
          <p>© 2025 Hifd Quran. May it serve the remembrance of Allah.</p>
          <div className="site-footer__language" aria-label="Language selector">
            <img className="globe-icon" src={icons.world} alt="" aria-hidden="true" />
            <Button variant="footer" size="small">English</Button>
            <Button variant="footer" size="small">عربي</Button>
          </div>
        </div>
      </div>
    </footer>
  )
}

export default Footer
