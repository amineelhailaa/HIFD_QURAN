import {useCallback, useEffect, useRef, useState} from 'react'
import {Link} from 'react-router-dom'
import Button from '../components/ui/Button.jsx'
import LoadingSpinner from '../components/ui/LoadingSpinner.jsx'
import useAuth from '../auth/useAuth.js'
import {getDisplayName} from '../lib/keycloak.js'
import {
  archiveMemorizationPlan,
  getMemorizationDashboard,
  resetMemorizationPlan,
  startNextSession,
} from '../lib/api.js'
import bookIcon from '../assets/icons/dashboard-book.svg'
import calendarIcon from '../assets/icons/dashboard-calendar.svg'
import clockIcon from '../assets/icons/dashboard-clock.svg'
import fireIcon from '../assets/icons/dashboard-fire.svg'
import progressIcon from '../assets/icons/dashboard-progress.svg'
import targetIcon from '../assets/icons/dashboard-target.svg'
import quranSketch from '../assets/images/dashboard-quran-sketch.png'
import logo from '../assets/images/logo.png'

const TOTAL_AYAHS = 6236
const TOTAL_SURAHS = 114
const SURAH_AYAH_COUNTS = [
  7, 286, 200, 176, 120, 165, 206, 75, 129, 109, 123, 111, 43, 52, 99, 128, 111, 110, 98,
  135, 112, 78, 118, 64, 77, 227, 93, 88, 69, 60, 34, 30, 73, 54, 45, 83, 182, 88, 75, 85,
  54, 53, 89, 59, 37, 35, 38, 29, 18, 45, 60, 49, 62, 55, 78, 96, 29, 22, 24, 13, 14, 11,
  11, 18, 12, 12, 30, 52, 52, 44, 28, 28, 20, 56, 40, 31, 50, 40, 46, 42, 29, 19, 36, 25,
  22, 17, 19, 26, 30, 20, 15, 21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3, 9, 5, 4, 7, 3, 6,
  3, 5, 4, 5, 6,
]

const navItems = [
  {id: 'overview', label: 'Overview', icon: progressIcon},
  {id: 'plan', label: 'Plan', icon: targetIcon},
  {id: 'quran', label: 'Quran', icon: bookIcon, to: '/#quran'},
]

function DashboardPage() {
  const {logout} = useAuth()
  const [dashboard, setDashboard] = useState(null)
  const [isLoading, setIsLoading] = useState(true)
  const [isStartingSession, setIsStartingSession] = useState(false)
  const [activeTab, setActiveTab] = useState('overview')
  const [planAction, setPlanAction] = useState('')
  const [planNotice, setPlanNotice] = useState('')
  const [planError, setPlanError] = useState('')
  const [error, setError] = useState('')

  const displayName = getDisplayName()

  const loadDashboard = useCallback(async () => {
    setIsLoading(true)
    setError('')

    try {
      const payload = await getMemorizationDashboard()
      setDashboard(payload)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    let isMounted = true

    async function loadInitialDashboard() {
      try {
        const payload = await getMemorizationDashboard()

        if (!isMounted) {
          return
        }

        setDashboard(payload)
        setError('')
      } catch (requestError) {
        if (isMounted) {
          setError(requestError.message)
        }
      } finally {
        if (isMounted) {
          setIsLoading(false)
        }
      }
    }

    loadInitialDashboard()

    return () => {
      isMounted = false
    }
  }, [])

  const activePlan = dashboard?.activePlan ?? null
  const progress = dashboard?.progress ?? null
  const activeSession = dashboard?.activeSession ?? null
  const streak = dashboard?.streak ?? null

  async function handleStartSession() {
    if (!activePlan?.planId) {
      return
    }

    setIsStartingSession(true)
    setError('')

    try {
      const session = await startNextSession(activePlan.planId)
      setDashboard((current) => ({
        ...current,
        activeSession: session,
      }))
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setIsStartingSession(false)
    }
  }

  async function handlePlanAction(action) {
    if (!activePlan?.planId) {
      return
    }

    setPlanAction(action)
    setPlanNotice('')
    setPlanError('')

    try {
      if (action === 'reset') {
        await resetMemorizationPlan(activePlan.planId)
        setPlanNotice('Your plan has been reset.')
      } else {
        await archiveMemorizationPlan(activePlan.planId)
        setPlanNotice('Your plan has been paused.')
      }

      await loadDashboard()
    } catch (requestError) {
      setPlanError(requestError.message)
    } finally {
      setPlanAction('')
    }
  }

  return (
    <div className="student-dashboard">
      <DashboardSidebar activeTab={activeTab} onTabChange={setActiveTab} />
      <main className="student-dashboard__main">
        <DashboardTopbar displayName={displayName} onLogout={logout} />

        {isLoading && (
          <section className="dashboard-panel dashboard-panel--state" aria-live="polite">
            <LoadingSpinner label="Opening your learning space" />
          </section>
        )}

        {!isLoading && error && (
          <section className="dashboard-panel dashboard-panel--state" aria-live="polite">
            <h1>We could not open your learning space</h1>
            <p>{error}</p>
            <Button onClick={loadDashboard}>Try again</Button>
          </section>
        )}

        {!isLoading && !error && activeTab === 'overview' && (
          <>
            <StreakPanel streak={streak} />

            {!activePlan && <NoPlanPanel />}

            {activePlan && (
              <>
                <div className="student-dashboard__grid">
                  <SessionPanel activeSession={activeSession} />
                  <ProgressPanel activePlan={activePlan} progress={progress} />
                  <PlanPanel activePlan={activePlan} progress={progress} />
                  <NextSessionPanel
                    activePlan={activePlan}
                    activeSession={activeSession}
                    isStartingSession={isStartingSession}
                    onStartSession={handleStartSession}
                  />
                </div>
              </>
            )}
          </>
        )}

        {!isLoading && !error && activeTab === 'plan' && (
          <PlanTab
            activePlan={activePlan}
            progress={progress}
            isUpdating={Boolean(planAction)}
            currentAction={planAction}
            notice={planNotice}
            error={planError}
            onResetPlan={() => handlePlanAction('reset')}
            onArchivePlan={() => handlePlanAction('archive')}
          />
        )}
      </main>
    </div>
  )
}

function DashboardSidebar({activeTab, onTabChange}) {
  return (
    <aside className="dashboard-sidebar" aria-label="Student learning area">
      <Link className="dashboard-sidebar__brand" to="/">
        <img src={logo} alt="" aria-hidden="true" />
        <span>Hifd Quran</span>
      </Link>

      <nav className="dashboard-sidebar__nav" aria-label="Learning navigation">
        {navItems.map((item) => {
          const className = `dashboard-sidebar__link${activeTab === item.id ? ' is-active' : ''}`

          if (item.to) {
            return (
              <Link className={className} key={item.id} to={item.to}>
                <AssetIcon src={item.icon} />
                <span>{item.label}</span>
              </Link>
            )
          }

          return (
            <button
              className={className}
              key={item.id}
              type="button"
              aria-pressed={activeTab === item.id}
              onClick={() => onTabChange(item.id)}
            >
              <AssetIcon src={item.icon} />
              <span>{item.label}</span>
            </button>
          )
        })}
      </nav>

      <div className="dashboard-sidebar__verse">
        <p>And recite the Quran with measured recitation.</p>
        <strong>Al-Muzzammil 73:4</strong>
        <img src={quranSketch} alt="" aria-hidden="true" />
      </div>
    </aside>
  )
}

function DashboardTopbar({displayName, onLogout}) {
  const initials = getInitials(displayName)
  const [isMenuOpen, setIsMenuOpen] = useState(false)
  const menuRef = useRef(null)

  useEffect(() => {
    function closeOnPointerDown(event) {
      if (!menuRef.current?.contains(event.target)) {
        setIsMenuOpen(false)
      }
    }

    function closeOnEscape(event) {
      if (event.key === 'Escape') {
        setIsMenuOpen(false)
      }
    }

    document.addEventListener('pointerdown', closeOnPointerDown)
    document.addEventListener('keydown', closeOnEscape)

    return () => {
      document.removeEventListener('pointerdown', closeOnPointerDown)
      document.removeEventListener('keydown', closeOnEscape)
    }
  }, [])

  return (
    <header className="dashboard-topbar">
      <div>
        <p className="dashboard-topbar__eyebrow">Assalamu alaikum,</p>
        <h1>{displayName}</h1>
        <p>Every ayah you memorize is a light carried forward.</p>
      </div>
      <div className="dashboard-topbar__actions">
        <div className="dashboard-profile-menu" ref={menuRef}>
          <button
            className="dashboard-profile-button"
            type="button"
            aria-expanded={isMenuOpen}
            aria-haspopup="menu"
            onClick={() => setIsMenuOpen((open) => !open)}
          >
            <span>{initials}</span>
          </button>
          {isMenuOpen && (
            <div className="dashboard-profile-menu__content" role="menu">
              <button type="button" role="menuitem" onClick={onLogout}>Logout</button>
            </div>
          )}
        </div>
      </div>
    </header>
  )
}

function StreakPanel({streak}) {
  const week = buildWeek(streak)
  const currentStreak = streak?.currentStreak ?? 0

  return (
    <section className="dashboard-panel dashboard-streak" aria-labelledby="streak-title">
      <div>
        <div className="dashboard-panel__title">
          <AssetIcon src={fireIcon} />
          <h2 id="streak-title">Your Streak</h2>
        </div>
        <p>Keep a steady rhythm, even when the daily portion is small.</p>
      </div>
      <div className="dashboard-week" aria-label="Recent streak activity">
        {week.map((day) => (
          <div className="dashboard-week__day" key={day.label}>
            <span>{day.label}</span>
            <span className={`dashboard-week__marker dashboard-week__marker--${day.state}`} />
          </div>
        ))}
      </div>
      <div className="dashboard-streak__total">
        <strong>{currentStreak}</strong>
        <span>Days streak</span>
      </div>
    </section>
  )
}

function SessionPanel({activeSession}) {
  const summary = summarizeSession(activeSession)

  return (
    <section className="dashboard-panel dashboard-session" aria-labelledby="session-title">
      <PanelHeading icon={calendarIcon} title="Last Session" titleId="session-title" />
      {activeSession ? (
        <div className="dashboard-session__body">
          <div>
            <span className="dashboard-badge">{formatStatus(activeSession.status)}</span>
            <h3>{summary.title}</h3>
            <p>{summary.range}</p>
            <div className="dashboard-session__stats">
              <span><AssetIcon src={progressIcon} size={16} />{summary.learnedAyahCount} verses learned</span>
              <span><AssetIcon src={clockIcon} />{summary.completedTime}</span>
            </div>
          </div>
          <img src={quranSketch} alt="" aria-hidden="true" />
        </div>
      ) : (
        <EmptyPanelText
          title="No session yet"
          text="Your latest lesson will appear here after you begin practicing."
        />
      )}
    </section>
  )
}

function ProgressPanel({activePlan, progress}) {
  const completion = normalizePercent(progress?.completionPct)
  const memorized = progress?.totalMemorized ?? 0
  const remaining = progress?.remainingAyahs ?? TOTAL_AYAHS - memorized
  const surahsCompleted = countCompletedSurahs(memorized, activePlan?.direction)

  return (
    <section className="dashboard-panel dashboard-progress" aria-labelledby="progress-title">
      <PanelHeading icon={progressIcon} title="Quran Progress" titleId="progress-title" />
      <div className="dashboard-progress__body">
        <CircularProgress value={completion} />
        <span className="dashboard-progress__divider" aria-hidden="true" />
        <dl className="dashboard-progress__details">
          <div>
            <dt>Verses learned</dt>
            <dd>{formatNumber(memorized)}</dd>
          </div>
          <div>
            <dt>Verses remaining</dt>
            <dd>{formatNumber(Math.max(0, remaining))}</dd>
          </div>
          <div>
            <dt>Surahs completed</dt>
            <dd>{surahsCompleted} / {TOTAL_SURAHS}</dd>
          </div>
        </dl>
      </div>
    </section>
  )
}

function PlanPanel({activePlan, progress}) {
  const completion = normalizePercent(progress?.completionPct)

  return (
    <section className="dashboard-panel dashboard-plan" aria-labelledby="plan-title">
      <PanelHeading
        title="Your Learning Plan"
        titleId="plan-title"
        icon={progressIcon}
        action={<Link to="/start-memorizing">View plan</Link>}
      />
      <span className="dashboard-panel__label">Learning path</span>
      <div className="dashboard-plan__heading">
        <h3>{formatDirection(activePlan.direction)}</h3>
        <span>{formatStatus(activePlan.status)}</span>
      </div>
      <p>Started {formatDate(activePlan.createdAt)}</p>
      <div className="dashboard-plan__position">
        <div>
          <span>Where you are</span>
          <strong>{formatReference(activePlan.currentSurahRank, activePlan.currentAyahRank)}</strong>
        </div>
        <div className="dashboard-plan__bar" aria-label={`${completion}% complete`}>
          <span style={{width: `${completion}%`}} />
        </div>
        <div>
          <span>Learned</span>
          <strong>{completion}%</strong>
        </div>
      </div>
    </section>
  )
}

function NextSessionPanel({activePlan, activeSession, isStartingSession, onStartSession}) {
  return (
    <section className="dashboard-panel dashboard-next" aria-labelledby="next-session-title">
      <PanelHeading
        icon={calendarIcon}
        title={activeSession ? 'Continue Lesson' : 'Next Lesson'}
        titleId="next-session-title"
      />
      <span className="dashboard-badge">{activeSession ? 'Ready now' : 'Ready'}</span>
      <h3>{activeSession ? 'Continue your current lesson' : formatReference(activePlan.currentSurahRank, activePlan.currentAyahRank)}</h3>
      <p>
        {activeSession
          ? "Pick up from the verses you already opened and finish today's practice."
          : 'Begin your next verses with listening, practice, and recitation.'}
      </p>
      <Button disabled={Boolean(activeSession) || isStartingSession} onClick={onStartSession}>
        <AssetIcon src={targetIcon} size={17} />
        {isStartingSession ? 'Opening...' : activeSession ? 'Lesson already open' : 'Begin lesson'}
      </Button>
    </section>
  )
}

function PlanTab({
  activePlan,
  progress,
  isUpdating,
  currentAction,
  notice,
  error,
  onResetPlan,
  onArchivePlan,
}) {
  if (!activePlan) {
    return <NoPlanPanel />
  }

  const completion = normalizePercent(progress?.completionPct)

  return (
    <section className="dashboard-panel dashboard-plan-tab" aria-labelledby="plan-tab-title">
      <PanelHeading icon={targetIcon} title="Plan" titleId="plan-tab-title" />

      <div className="dashboard-plan-tab__summary">
        <div>
          <span className="dashboard-panel__label">Current path</span>
          <h3>{formatDirection(activePlan.direction)}</h3>
          <p>Started {formatDate(activePlan.createdAt)}</p>
        </div>
        <span className="dashboard-badge">{formatStatus(activePlan.status)}</span>
      </div>

      <div className="dashboard-plan-tab__grid">
        <div>
          <span>Current place</span>
          <strong>{formatReference(activePlan.currentSurahRank, activePlan.currentAyahRank)}</strong>
        </div>
        <div>
          <span>Learned</span>
          <strong>{completion}%</strong>
        </div>
        <div>
          <span>Verses learned</span>
          <strong>{formatNumber(progress?.totalMemorized ?? 0)}</strong>
        </div>
      </div>

      <div className="dashboard-plan-tab__meter" aria-label={`${completion}% complete`}>
        <span style={{width: `${completion}%`}} />
      </div>

      <div className="dashboard-plan-tab__actions" aria-label="Plan options">
        <Button as={Link} to="/start-memorizing" variant="outline">Adjust plan</Button>
        <Button disabled={isUpdating} onClick={onResetPlan} variant="outline">
          {currentAction === 'reset' ? 'Resetting...' : 'Reset plan'}
        </Button>
        <Button disabled={isUpdating} onClick={onArchivePlan} variant="ghost">
          {currentAction === 'archive' ? 'Pausing...' : 'Pause plan'}
        </Button>
      </div>

      {(notice || error) && (
        <p className={`dashboard-plan-tab__message${error ? ' is-error' : ''}`} role="status">
          {error || notice}
        </p>
      )}
    </section>
  )
}

function NoPlanPanel() {
  return (
    <section className="dashboard-panel dashboard-empty-plan">
      <img src={quranSketch} alt="" aria-hidden="true" />
      <div>
        <span className="dashboard-panel__label">Set up your learning</span>
        <h2>No learning plan yet</h2>
        <p>Choose your reciter, path, and daily rhythm to begin memorizing with a clear routine.</p>
        <Button as={Link} to="/start-memorizing">Start memorizing</Button>
      </div>
    </section>
  )
}

function PanelHeading({icon, title, titleId, action}) {
  return (
    <div className="dashboard-panel__heading">
      <div>
        {icon && <AssetIcon src={icon} />}
        <h2 id={titleId}>{title}</h2>
      </div>
      {action && <span>{action}</span>}
    </div>
  )
}

function EmptyPanelText({title, text}) {
  return (
    <div className="dashboard-panel__empty">
      <h3>{title}</h3>
      <p>{text}</p>
    </div>
  )
}

function AssetIcon({src, size = 21}) {
  return (
    <img
      className="dashboard-asset-icon"
      src={src}
      alt=""
      width={size}
      height={size}
      style={{'--dashboard-icon-size': `${size}px`}}
      aria-hidden="true"
    />
  )
}

function CircularProgress({value}) {
  return (
    <div className="dashboard-progress-ring" style={{'--dashboard-progress': value}}>
      <svg viewBox="0 0 120 120" aria-hidden="true">
        <circle className="dashboard-progress-ring__track" cx="60" cy="60" r="49" />
        <circle className="dashboard-progress-ring__value" cx="60" cy="60" r="49" pathLength="100" />
      </svg>
      <div>
        <strong>{value}%</strong>
        <span>Memorized</span>
      </div>
    </div>
  )
}

function summarizeSession(session) {
  const blocks = session?.blocks ?? []
  const completedBlocks = blocks.filter((block) => block.phase === 'COMPLETED')
  const learnedAyahs = completedBlocks.flatMap((block) => block.ayahViews ?? [])
  const lastAyah = learnedAyahs[learnedAyahs.length - 1]
  const lastAyahRank = getAyahRank(lastAyah)

  return {
    title: lastAyah?.surahName ?? '_',
    range: lastAyahRank ? `Ayah ${lastAyahRank}` : 'Ayah _',
    learnedAyahCount: learnedAyahs.length,
    completedTime: formatSessionTime(getSessionCompletedAt(session)),
  }
}

function getAyahRank(ayah) {
  return ayah?.rankInSurah ?? ayah?.ayahRankInSurah ?? ayah?.ayahRank ?? ayah?.rank ?? null
}

function getSessionCompletedAt(session) {
  return session?.completedAt ?? session?.finishedAt ?? session?.endedAt ?? null
}

function buildWeek(streak) {
  const today = new Date()
  const lastActiveDate = streak?.lastActiveDate ? new Date(`${streak.lastActiveDate}T00:00:00`) : null

  return Array.from({length: 7}, (_, index) => {
    const date = new Date(today)
    date.setDate(today.getDate() - (6 - index))
    const isToday = date.toDateString() === today.toDateString()
    const isLastActive = lastActiveDate && date.toDateString() === lastActiveDate.toDateString()
    const state = isToday && streak?.completedToday
      ? 'done'
      : isToday
        ? 'today'
        : isLastActive
          ? 'done'
          : 'empty'

    return {
      label: date.toLocaleDateString(undefined, {weekday: 'short'}),
      state,
    }
  })
}

function getInitials(name) {
  return name
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase())
    .join('') || 'ST'
}

function normalizePercent(value) {
  const number = Number(value ?? 0)

  if (!Number.isFinite(number)) {
    return 0
  }

  return Math.max(0, Math.min(100, Math.round(number)))
}

function countCompletedSurahs(totalMemorized, direction) {
  let remainingAyahs = Number(totalMemorized ?? 0)

  if (!Number.isFinite(remainingAyahs) || remainingAyahs <= 0) {
    return 0
  }

  const counts = direction === 'BACK_TO_FRONT'
    ? [...SURAH_AYAH_COUNTS].reverse()
    : SURAH_AYAH_COUNTS

  let completed = 0

  for (const ayahCount of counts) {
    if (remainingAyahs < ayahCount) {
      break
    }

    remainingAyahs -= ayahCount
    completed += 1
  }

  return completed
}

function formatNumber(value) {
  return new Intl.NumberFormat().format(value)
}

function formatDirection(direction) {
  return direction === 'BACK_TO_FRONT' ? 'An-Nas to Al-Fatihah' : 'Al-Fatihah to An-Nas'
}

function formatStatus(status) {
  if (status === 'IN_PROGRESS' || status === 'ACTIVE') {
    return 'Keep going'
  }

  if (status === 'FINISHED' || status === 'COMPLETED') {
    return 'Completed'
  }

  if (status === 'ARCHIVED') {
    return 'Paused'
  }

  return 'Ready'
}

function formatReference(surahRank, ayahRank) {
  if (!surahRank || !ayahRank) {
    return 'Place not set yet'
  }

  return `Surah ${surahRank}, Ayah ${ayahRank}`
}

function formatDate(value) {
  if (!value) {
    return 'recently'
  }

  return new Intl.DateTimeFormat(undefined, {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  }).format(new Date(value))
}

function formatSessionTime(value) {
  if (!value) {
    return 'Latest lesson'
  }

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return 'Latest lesson'
  }

  return new Intl.DateTimeFormat(undefined, {
    month: 'short',
    day: 'numeric',
    hour: 'numeric',
    minute: '2-digit',
  }).format(date)
}

export default DashboardPage
