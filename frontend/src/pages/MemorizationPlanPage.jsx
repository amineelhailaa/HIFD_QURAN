import {useEffect, useMemo, useState} from 'react'
import Footer from '../components/layout/Footer.jsx'
import Header from '../components/layout/Header.jsx'
import Button from '../components/ui/Button.jsx'
import quranMoshaf from '../assets/images/quran-moshaf.png'
import {
  createMemorizationPlan,
  getMemorizationDashboard,
  listReciters,
  startNextSession,
} from '../lib/api.js'

const steps = [
  {id: 'reciter', label: 'Reciter'},
  {id: 'direction', label: 'Direction'},
  {id: 'pace', label: 'Pace'},
]

const fallbackReciters = [
  {id: '', displayName: 'Mishary Rashid Alafasy', name: 'ar.alafasy'},
]

function formatDirection(direction) {
  return direction === 'BACK_TO_FRONT' ? 'From An-Nas to Al-Fatihah' : 'From Al-Fatihah to An-Nas'
}

function MemorizationPlanPage() {
  const [stepIndex, setStepIndex] = useState(0)
  const [reciters, setReciters] = useState([])
  const [dashboard, setDashboard] = useState(null)
  const [isLoading, setIsLoading] = useState(true)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [isStartingSession, setIsStartingSession] = useState(false)
  const [needsAuth, setNeedsAuth] = useState(false)
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const [plan, setPlan] = useState({
    reciterId: '',
    direction: 'FRONT_TO_BACK',
    ayahsPerBlock: 5,
    blocksPerSession: 3,
  })

  useEffect(() => {
    let isMounted = true

    async function loadPlanContext() {
      setIsLoading(true)
      setError('')

      const [recitersResult, dashboardResult] = await Promise.allSettled([
        listReciters(),
        getMemorizationDashboard(),
      ])

      if (!isMounted) {
        return
      }

      if (recitersResult.status === 'fulfilled') {
        const recitersData = recitersResult.value
        const normalizedReciters = recitersData?.length ? recitersData : fallbackReciters
        setReciters(normalizedReciters)
        setPlan((current) => ({
          ...current,
          reciterId: current.reciterId || normalizedReciters[0]?.id || '',
        }))
      } else {
        setReciters(fallbackReciters)
        setPlan((current) => ({
          ...current,
          reciterId: current.reciterId || fallbackReciters[0].id,
        }))
      }

      if (dashboardResult.status === 'fulfilled') {
        setDashboard(dashboardResult.value)
        setNeedsAuth(false)
      } else {
        const requestError = dashboardResult.reason
        setNeedsAuth(requestError.status === 401)
        setError(
          requestError.status === 401
            ? 'Sign in first so the plan can be attached to your student profile.'
            : requestError.message,
        )
      }

      if (recitersResult.status === 'rejected' && dashboardResult.status === 'fulfilled') {
        setError(recitersResult.reason.message)
      }

      setIsLoading(false)
    }

    loadPlanContext()

    return () => {
      isMounted = false
    }
  }, [])

  const activePlan = dashboard?.activePlan
  const progress = dashboard?.progress
  const streak = dashboard?.streak

  const selectedReciter = useMemo(
    () => reciters.find((reciter) => reciter.id === plan.reciterId) ?? reciters[0],
    [plan.reciterId, reciters],
  )

  const sessionAyahCount = plan.ayahsPerBlock * plan.blocksPerSession
  const canCreate = Boolean(plan.reciterId) && !isSubmitting && !activePlan && !needsAuth

  function updatePlan(field, value) {
    setPlan((current) => ({
      ...current,
      [field]: value,
    }))
  }

  function goNext() {
    setStepIndex((current) => Math.min(current + 1, steps.length - 1))
  }

  function goBack() {
    setStepIndex((current) => Math.max(current - 1, 0))
  }

  async function handleCreatePlan() {
    setIsSubmitting(true)
    setError('')
    setNotice('')

    try {
      const createdPlan = await createMemorizationPlan(plan)
      setNotice('Your memorization plan is ready.')
      setDashboard((current) => ({
        ...current,
        activePlan: {
          planId: createdPlan.planId,
          status: 'IN_PROGRESS',
          direction: plan.direction,
          currentSurahRank: plan.direction === 'BACK_TO_FRONT' ? 114 : 1,
          currentAyahRank: plan.direction === 'BACK_TO_FRONT' ? 6 : 1,
          createdAt: new Date().toISOString(),
        },
        progress: null,
      }))
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setIsSubmitting(false)
    }
  }

  async function handleStartSession() {
    if (!activePlan?.planId) {
      return
    }

    setIsStartingSession(true)
    setError('')
    setNotice('')

    try {
      const session = await startNextSession(activePlan.planId)
      setDashboard((current) => ({
        ...current,
        activeSession: session,
      }))
      setNotice('The next session is open. Continue with learn, practice, then test.')
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setIsStartingSession(false)
    }
  }

  return (
    <div className="home plan-page">
      <Header />
      <main>
        <section className="plan-hero" aria-labelledby="plan-title">
          <div className="container plan-hero__inner">
            <div className="plan-hero__content">
              <span className="plan-hero__eyebrow">Memorization Plan</span>
              <h1 id="plan-title">Shape a steady hifd rhythm.</h1>
              <p>
                Choose the reciter, direction, and session pace. The backend
                keeps one active plan per student, so the next step stays clear.
              </p>
            </div>
            <div className="plan-hero__media" aria-hidden="true">
              <img src={quranMoshaf} alt="" />
            </div>
          </div>
        </section>

        <section className="plan-workspace" aria-label="Plan setup">
          <div className="container plan-workspace__inner">
            <aside className="plan-sidebar" aria-label="Setup progress">
              <ol className="plan-steps">
                {steps.map((step, index) => (
                  <li
                    className={`plan-steps__item${index === stepIndex ? ' is-active' : ''}${
                      index < stepIndex ? ' is-complete' : ''
                    }`}
                    key={step.id}
                  >
                    <span>{index + 1}</span>
                    <strong>{step.label}</strong>
                  </li>
                ))}
              </ol>

              <div className="plan-summary">
                <span>Session shape</span>
                <strong>{sessionAyahCount} ayahs</strong>
                <p>
                  {plan.blocksPerSession} blocks with {plan.ayahsPerBlock} ayahs each.
                </p>
              </div>
            </aside>

            <div className="plan-panel">
              {isLoading && (
                <div className="plan-state">
                  <span>Loading plan context...</span>
                </div>
              )}

              {!isLoading && activePlan && (
                <ActivePlanView
                  activePlan={activePlan}
                  progress={progress}
                  streak={streak}
                  isStartingSession={isStartingSession}
                  onStartSession={handleStartSession}
                />
              )}

              {!isLoading && !activePlan && (
                <PlanWizard
                  canCreate={canCreate}
                  plan={plan}
                  reciters={reciters}
                  selectedReciter={selectedReciter}
                  sessionAyahCount={sessionAyahCount}
                  stepIndex={stepIndex}
                  isSubmitting={isSubmitting}
                  onBack={goBack}
                  onCreate={handleCreatePlan}
                  onNext={goNext}
                  onUpdate={updatePlan}
                />
              )}

              {(error || notice) && (
                <p className={`plan-message${error ? ' plan-message--error' : ''}`}>
                  {error || notice}
                </p>
              )}
            </div>
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}

function PlanWizard({
  canCreate,
  plan,
  reciters,
  selectedReciter,
  sessionAyahCount,
  stepIndex,
  isSubmitting,
  onBack,
  onCreate,
  onNext,
  onUpdate,
}) {
  const isLastStep = stepIndex === steps.length - 1

  return (
    <form className="plan-form" onSubmit={(event) => event.preventDefault()}>
      {stepIndex === 0 && (
        <fieldset className="plan-fieldset">
          <legend>Choose a reciter</legend>
          <p>Pick the voice that will guide the listening part of every block.</p>
          <div className="reciter-picker">
            {reciters.map((reciter) => (
              <label
                className={`reciter-option${plan.reciterId === reciter.id ? ' is-selected' : ''}`}
                key={reciter.id || reciter.name}
              >
                <input
                  checked={plan.reciterId === reciter.id}
                  disabled={!reciter.id}
                  name="reciterId"
                  onChange={() => onUpdate('reciterId', reciter.id)}
                  type="radio"
                  value={reciter.id}
                />
                <span>{reciter.displayName || reciter.name}</span>
                <small>{reciter.name}</small>
              </label>
            ))}
          </div>
        </fieldset>
      )}

      {stepIndex === 1 && (
        <fieldset className="plan-fieldset">
          <legend>Set direction</legend>
          <p>Start from the opening of the mushaf, or build from the shorter surahs upward.</p>
          <div className="direction-options">
            <label className={`direction-option${plan.direction === 'FRONT_TO_BACK' ? ' is-selected' : ''}`}>
              <input
                checked={plan.direction === 'FRONT_TO_BACK'}
                name="direction"
                onChange={() => onUpdate('direction', 'FRONT_TO_BACK')}
                type="radio"
              />
              <strong>Al-Fatihah first</strong>
              <span>Classic order through the mushaf.</span>
            </label>
            <label className={`direction-option${plan.direction === 'BACK_TO_FRONT' ? ' is-selected' : ''}`}>
              <input
                checked={plan.direction === 'BACK_TO_FRONT'}
                name="direction"
                onChange={() => onUpdate('direction', 'BACK_TO_FRONT')}
                type="radio"
              />
              <strong>An-Nas first</strong>
              <span>Begin with the shorter final surahs.</span>
            </label>
          </div>
        </fieldset>
      )}

      {stepIndex === 2 && (
        <fieldset className="plan-fieldset">
          <legend>Choose pace</legend>
          <p>Keep each session small enough to finish with recall and testing.</p>
          <div className="pace-grid">
            <label className="pace-control">
              <span>Ayahs per block</span>
              <input
                max="20"
                min="1"
                onChange={(event) => onUpdate('ayahsPerBlock', Number(event.target.value))}
                type="range"
                value={plan.ayahsPerBlock}
              />
              <strong>{plan.ayahsPerBlock}</strong>
            </label>
            <label className="pace-control">
              <span>Blocks per session</span>
              <input
                max="10"
                min="1"
                onChange={(event) => onUpdate('blocksPerSession', Number(event.target.value))}
                type="range"
                value={plan.blocksPerSession}
              />
              <strong>{plan.blocksPerSession}</strong>
            </label>
          </div>
          <div className="review-strip">
            <span>Review</span>
            <strong>{sessionAyahCount} ayahs per session</strong>
            <small>
              {selectedReciter?.displayName || selectedReciter?.name} · {formatDirection(plan.direction)}
            </small>
          </div>
        </fieldset>
      )}

      <div className="plan-form__actions">
        <Button disabled={stepIndex === 0} onClick={onBack} variant="outline">
          Back
        </Button>
        {!isLastStep && (
          <Button disabled={stepIndex === 0 && !plan.reciterId} onClick={onNext}>
            Next
          </Button>
        )}
        {isLastStep && (
          <Button disabled={!canCreate} onClick={onCreate}>
            {isSubmitting ? 'Creating...' : 'Create plan'}
          </Button>
        )}
      </div>
    </form>
  )
}

function ActivePlanView({activePlan, progress, streak, isStartingSession, onStartSession}) {
  return (
    <div className="active-plan">
      <span className="active-plan__eyebrow">Active plan found</span>
      <h2>Your current plan is already in progress.</h2>
      <p>
        The setup steps are hidden because the backend allows one active plan at a time.
      </p>

      <dl className="active-plan__metrics">
        <div>
          <dt>Current ayah</dt>
          <dd>
            {activePlan.currentSurahRank}:{activePlan.currentAyahRank}
          </dd>
        </div>
        <div>
          <dt>Progress</dt>
          <dd>{progress?.completionPct ? `${Number(progress.completionPct).toFixed(1)}%` : 'In progress'}</dd>
        </div>
        <div>
          <dt>Streak</dt>
          <dd>{streak?.currentStreak ?? 0} days</dd>
        </div>
      </dl>

      <div className="active-plan__footer">
        <span>{formatDirection(activePlan.direction)}</span>
        <Button disabled={isStartingSession} onClick={onStartSession}>
          {isStartingSession ? 'Opening...' : 'Start next session'}
        </Button>
      </div>
    </div>
  )
}

export default MemorizationPlanPage
