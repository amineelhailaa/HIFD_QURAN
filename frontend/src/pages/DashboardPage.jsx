import {useEffect, useRef, useState} from 'react'
import {Link, useNavigate, useSearchParams} from 'react-router-dom'
import InsightsTab from '../components/dashboard/InsightsTab.jsx'
import PlanTab from '../components/dashboard/PlanTab.jsx'
import {CircularProgress, EmptyPanelText, NoPlanPanel, PanelHeading} from '../components/dashboard/DashboardPrimitives.jsx'
import DashboardSidebar from '../components/layout/DashboardSidebar.jsx'
import AssetIcon from '../components/ui/DashboardAssetIcon.jsx'
import Button from '../components/ui/Button.jsx'
import LoadingSpinner from '../components/ui/LoadingSpinner.jsx'
import useAuth from '../auth/useAuth.js'
import {getDisplayName} from '../lib/keycloak.js'
import {formatAyahReference, SURAH_AYAH_COUNTS} from '../lib/quranReferences.js'
import {
  archiveMemorizationPlan,
  getMemorizationDashboard,
  getMemorizationPrediction,
  listReciters,
  resetMemorizationPlan,
  startNextSession,
  updateMemorizationPlanSettings,
} from '../lib/api.js'
import calendarIcon from '../assets/icons/dashboard-calendar.svg'
import checkIcon from '../assets/icons/dashboard-check.svg'
import clockIcon from '../assets/icons/dashboard-clock.svg'
import fireIcon from '../assets/icons/dashboard-fire.svg'
import progressIcon from '../assets/icons/dashboard-progress.svg'
import targetIcon from '../assets/icons/dashboard-target.svg'
import quranSketch from '../assets/images/dashboard-quran-sketch.png'

const TOTAL_AYAHS = 6236
const TOTAL_SURAHS = 114
const arabicNumberFormatter = new Intl.NumberFormat('ar-EG')

function DashboardPage() {
  const {logout} = useAuth()
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const tabParam = searchParams.get('tab')
  const [dashboard, setDashboard] = useState(null)
  const [reciters, setReciters] = useState([])
  const [isLoading, setIsLoading] = useState(true)
  const [isStartingSession, setIsStartingSession] = useState(false)
  const [planAction, setPlanAction] = useState('')
  const [planNotice, setPlanNotice] = useState('')
  const [planError, setPlanError] = useState('')
  const [planMutationVersion, setPlanMutationVersion] = useState(0)
  const [prediction, setPrediction] = useState(null)
  const [predictionError, setPredictionError] = useState(null)
  const [loadedPredictionPlanId, setLoadedPredictionPlanId] = useState(null)
  const [predictionRefreshKey, setPredictionRefreshKey] = useState(0)
  const [error, setError] = useState('')

  const displayName = getDisplayName()

  async function loadDashboard() {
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
  }

  useEffect(() => {
    let isMounted = true

    async function loadInitialDashboard() {
      try {
        const payload = await getMemorizationDashboard()
        const recitersPayload = await listReciters().catch(() => [])

        if (!isMounted) {
          return
        }

        setDashboard(payload)
        setReciters(recitersPayload)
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

  const activeTab = getDashboardTab(tabParam)
  const activePlan = dashboard?.activePlan ?? null
  const progress = dashboard?.progress ?? null
  const activeSession = dashboard?.activeSession ?? null
  const lastSession = dashboard?.lastSession ?? null
  const streak = dashboard?.streak ?? null
  const activePlanId = activePlan?.planId ?? null
  const activePredictionError = predictionError?.planId === activePlanId ? predictionError : null
  const isPredictionLoading = activeTab === 'insights'
    && Boolean(activePlanId)
    && loadedPredictionPlanId !== activePlanId
    && !activePredictionError

  useEffect(() => {
    if (activeTab !== 'insights' || !activePlanId || loadedPredictionPlanId === activePlanId) {
      return undefined
    }

    let isMounted = true

    getMemorizationPrediction(activePlanId)
      .then((payload) => {
        if (!isMounted) {
          return
        }

        setPrediction(payload)
        setLoadedPredictionPlanId(activePlanId)
      })
      .catch((requestError) => {
        if (!isMounted) {
          return
        }

        setPrediction(null)
        setPredictionError({
          message: requestError.message,
          planId: activePlanId,
          status: requestError.status,
        })
      })

    return () => {
      isMounted = false
    }
  }, [activeTab, activePlanId, loadedPredictionPlanId, predictionRefreshKey])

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
      navigate(`/memorization/session/${session.sessionId}`)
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
      setPlanMutationVersion((current) => current + 1)
    } catch (requestError) {
      setPlanError(requestError.message)
    } finally {
      setPlanAction('')
    }
  }

  async function handlePlanSettingsSave(settings) {
    if (!activePlan?.planId) {
      return
    }

    setPlanAction('settings')
    setPlanNotice('')
    setPlanError('')

    try {
      const updatedPlan = await updateMemorizationPlanSettings(activePlan.planId, settings)
      setDashboard((current) => ({
        ...current,
        activePlan: {
          ...current.activePlan,
          ...updatedPlan,
        },
      }))
      setPlanNotice('Your plan settings have been updated.')
      return true
    } catch (requestError) {
      setPlanError(requestError.message)
      return false
    } finally {
      setPlanAction('')
    }
  }

  function handleTabChange(tab) {
    if (tab === 'plan' || tab === 'insights') {
      setSearchParams({tab})
      return
    }

    setSearchParams({})
  }

  function handlePredictionRetry() {
    setPrediction(null)
    setPredictionError(null)
    setLoadedPredictionPlanId(null)
    setPredictionRefreshKey((current) => current + 1)
  }

  return (
    <div className="student-dashboard">
      <DashboardSidebar
        activeTab={activeTab}
        hasPlan={Boolean(activePlan)}
        isLessonOpening={isStartingSession}
        lessonTo={activeSession?.sessionId ? `/memorization/session/${activeSession.sessionId}` : undefined}
        onLessonOpen={activePlan && !activeSession ? handleStartSession : undefined}
        onTabChange={handleTabChange}
      />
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
                  <SessionPanel lastSession={lastSession} />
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
            key={`${activePlan?.planId ?? 'no-plan'}-${planMutationVersion}`}
            activePlan={activePlan}
            progress={progress}
            reciters={reciters}
            isUpdating={Boolean(planAction)}
            currentAction={planAction}
            notice={planNotice}
            error={planError}
            onSaveSettings={handlePlanSettingsSave}
            onResetPlan={() => handlePlanAction('reset')}
            onArchivePlan={() => handlePlanAction('archive')}
          />
        )}

        {!isLoading && !error && activeTab === 'insights' && (
          <InsightsTab
            activePlan={activePlan}
            activeSession={activeSession}
            isPredictionLoading={isPredictionLoading}
            isStartingSession={isStartingSession}
            prediction={loadedPredictionPlanId === activePlanId ? prediction : null}
            predictionError={activePredictionError}
            progress={progress}
            streak={streak}
            onRetryPrediction={handlePredictionRetry}
            onStartSession={handleStartSession}
          />
        )}
      </main>
    </div>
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
            <span className={`dashboard-week__marker dashboard-week__marker--${day.state}`}>
              {day.state === 'done' && <img src={checkIcon} alt="" aria-hidden="true" />}
            </span>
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

function SessionPanel({lastSession}) {
  const summary = summarizeSession(lastSession)

  return (
    <section className="dashboard-panel dashboard-session" aria-labelledby="session-title">
      <PanelHeading icon={calendarIcon} title="Last Session" titleId="session-title" />
      {lastSession ? (
        <div className="dashboard-session__body">
          <div>
            <span className="dashboard-badge">{formatStatus(lastSession.status)}</span>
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
          <strong>{formatAyahReference(activePlan.currentSurahRank, activePlan.currentAyahRank)}</strong>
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
      <h3>{activeSession ? 'Continue your current lesson' : formatAyahReference(activePlan.currentSurahRank, activePlan.currentAyahRank)}</h3>
      <p>
        {activeSession
          ? "Pick up from the verses you already opened and finish today's practice."
          : 'Begin your next verses with listening, practice, and recitation.'}
      </p>
      <Button
        as={activeSession ? Link : 'button'}
        disabled={!activeSession && isStartingSession}
        onClick={activeSession ? undefined : onStartSession}
        to={activeSession ? `/memorization/session/${activeSession.sessionId}` : undefined}
      >
        <AssetIcon src={targetIcon} size={17} />
        {isStartingSession ? 'Opening...' : activeSession ? 'Open lesson' : 'Begin lesson'}
      </Button>
    </section>
  )
}

function summarizeSession(session) {
  const blocks = session?.blocks ?? []
  const completedBlocks = blocks.filter((block) => block.phase === 'COMPLETED')
  const learnedAyahs = completedBlocks.flatMap((block) => block.ayahViews ?? [])
  const lastAyah = learnedAyahs[learnedAyahs.length - 1]

  return {
    title: lastAyah?.surahName ?? '_',
    range: formatArabicAyahRange(learnedAyahs),
    learnedAyahCount: learnedAyahs.length,
    completedTime: formatSessionTime(getSessionCompletedAt(session)),
  }
}

function formatArabicAyahRange(ayahs) {
  const firstAyah = ayahs[0]
  const lastAyah = ayahs[ayahs.length - 1]
  const firstRank = getAyahRank(firstAyah)
  const lastRank = getAyahRank(lastAyah)

  if (!firstRank || !lastRank) {
    return 'الآية _'
  }

  const isDifferentSurah =
    (firstAyah?.surahRank && lastAyah?.surahRank && firstAyah.surahRank !== lastAyah.surahRank) ||
    (firstAyah?.surahName && lastAyah?.surahName && firstAyah.surahName !== lastAyah.surahName)

  if (firstRank === lastRank && !isDifferentSurah) {
    return `الآية ${formatArabicNumber(lastRank)}`
  }

  if (isDifferentSurah) {
    return `من الآية ${formatArabicNumber(firstRank)} إلى الآية ${formatArabicNumber(lastRank)}`
  }

  return `الآيات ${formatArabicNumber(firstRank)}-${formatArabicNumber(lastRank)}`
}

function getDashboardTab(tabParam) {
  if (tabParam === 'plan' || tabParam === 'insights') {
    return tabParam
  }

  return 'overview'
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
  const activityDates = new Set(streak?.recentActivityDates ?? [])

  return Array.from({length: 7}, (_, index) => {
    const date = new Date(today)
    date.setDate(today.getDate() - (6 - index))
    const dateKey = toDateKey(date)
    const isToday = date.toDateString() === today.toDateString()
    const isLastActive = lastActiveDate && date.toDateString() === lastActiveDate.toDateString()
    const hasActivity = activityDates.size > 0 ? activityDates.has(dateKey) : isLastActive
    const state = hasActivity || (isToday && streak?.completedToday)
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

function toDateKey(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')

  return `${year}-${month}-${day}`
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

function formatArabicNumber(value) {
  return arabicNumberFormatter.format(value)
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
