import {Link} from 'react-router-dom'
import DashboardAssetIcon from '../ui/DashboardAssetIcon.jsx'
import bookIcon from '../../assets/icons/dashboard-book.svg'
import calendarIcon from '../../assets/icons/dashboard-calendar.svg'
import insightIcon from '../../assets/icons/Insight.svg'
import progressIcon from '../../assets/icons/dashboard-progress.svg'
import targetIcon from '../../assets/icons/dashboard-target.svg'
import quranSketch from '../../assets/images/dashboard-quran-sketch.png'
import logo from '../../assets/images/logo.png'

const navItems = [
  {id: 'overview', label: 'Overview', icon: progressIcon, to: '/dashboard'},
  {id: 'insights', label: 'Insights', icon: insightIcon, to: '/dashboard?tab=insights'},
  {id: 'plan', label: 'Plan', icon: targetIcon, to: '/dashboard?tab=plan'},
  {id: 'lesson', label: 'Lesson', icon: calendarIcon},
  {id: 'quran', label: 'Quran', icon: bookIcon, to: '/quran'},
]

function DashboardSidebar({
  activeTab,
  hasPlan = true,
  isLessonOpening = false,
  lessonTo,
  onLessonOpen,
  onTabChange,
}) {
  return (
    <aside className="dashboard-sidebar" aria-label="Student learning area">
      <Link className="dashboard-sidebar__brand" to="/">
        <img src={logo} alt="" aria-hidden="true" />
        <span>Hifd Quran</span>
      </Link>

      <nav className="dashboard-sidebar__nav" aria-label="Learning navigation">
        {navItems.map((item) => (
          <SidebarItem
            activeTab={activeTab}
            hasPlan={hasPlan}
            isLessonOpening={isLessonOpening}
            item={item}
            key={item.id}
            lessonTo={lessonTo}
            onLessonOpen={onLessonOpen}
            onTabChange={onTabChange}
          />
        ))}
      </nav>

      <div className="dashboard-sidebar__verse">
        <p>And recite the Quran with measured recitation.</p>
        <strong>Al-Muzzammil 73:4</strong>
        <img src={quranSketch} alt="" aria-hidden="true" />
      </div>
    </aside>
  )
}

function SidebarItem({
  activeTab,
  hasPlan,
  isLessonOpening,
  item,
  lessonTo,
  onLessonOpen,
  onTabChange,
}) {
  const className = `dashboard-sidebar__link${activeTab === item.id ? ' is-active' : ''}`
  const content = (
    <>
      <DashboardAssetIcon src={item.icon} />
      <span>{item.label}</span>
    </>
  )

  if (item.id === 'lesson') {
    if (lessonTo || !hasPlan) {
      return (
        <Link className={className} to={lessonTo ?? '/start-memorizing'}>
          {content}
        </Link>
      )
    }

    return (
      <button
        className={className}
        disabled={isLessonOpening || !onLessonOpen}
        type="button"
        aria-pressed={activeTab === item.id}
        onClick={onLessonOpen}
      >
        {content}
      </button>
    )
  }

  if (onTabChange && (item.id === 'overview' || item.id === 'insights' || item.id === 'plan')) {
    return (
      <button
        className={className}
        type="button"
        aria-pressed={activeTab === item.id}
        onClick={() => onTabChange(item.id)}
      >
        {content}
      </button>
    )
  }

  return (
    <Link className={className} to={item.to}>
      {content}
    </Link>
  )
}

export default DashboardSidebar
