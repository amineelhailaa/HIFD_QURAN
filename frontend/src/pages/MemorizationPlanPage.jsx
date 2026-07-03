import {useEffect, useMemo, useRef, useState} from 'react'
import {useNavigate} from 'react-router-dom'
import Footer from '../components/layout/Footer.jsx'
import Header from '../components/layout/Header.jsx'
import Button from '../components/ui/Button.jsx'
import LoadingSpinner from '../components/ui/LoadingSpinner.jsx'
import useAuth from '../auth/useAuth.js'
import pauseAudioIcon from '../assets/icons/pause_audio.svg'
import playAudioIcon from '../assets/icons/play_audio.svg'
import rightArrowIcon from '../assets/icons/Right arrow in black circular button.svg'
import {
  createMemorizationPlan,
  getMemorizationDashboard,
  getReciterAyahAudio,
  listReciters,
  startNextSession,
} from '../lib/api.js'
import {formatAyahReference} from '../lib/quranReferences.js'

const PREVIEW_AYAH_ID = 'f95f48e0-8690-38da-b62b-fa52a646cf12'

const steps = [
  {id: 'reciter', label: 'Reciter'},
  {id: 'direction', label: 'Path'},
  {id: 'pace', label: 'Daily practice'},
]

const fallbackReciters = [
  {id: '', displayName: 'Mishary Rashid Alafasy', name: 'ar.alafasy'},
]

function formatDirection(direction) {
  return direction === 'BACK_TO_FRONT' ? 'From An-Nas to Al-Fatihah' : 'From Al-Fatihah to An-Nas'
}

function MemorizationPlanPage() {
  const {authenticated, hasRole} = useAuth()
  const navigate = useNavigate()
  const canUseStudentApis = authenticated && hasRole('STUDENT')
  const [stepIndex, setStepIndex] = useState(0)
  const [reciters, setReciters] = useState([])
  const [dashboard, setDashboard] = useState(null)
  const [isLoading, setIsLoading] = useState(true)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [isStartingSession, setIsStartingSession] = useState(false)
  const [needsAuth, setNeedsAuth] = useState(false)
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
        canUseStudentApis ? getMemorizationDashboard() : Promise.resolve(null),
      ])

      if (!isMounted) {
        return
      }

      if (recitersResult.status === 'fulfilled') {
        const recitersData = recitersResult.value
        const normalizedReciters = recitersData?.length ? recitersData : fallbackReciters
        setReciters(normalizedReciters)
      } else {
        setReciters(fallbackReciters)
      }

      if (!canUseStudentApis) {
        setDashboard(null)
        setNeedsAuth(true)
        setError(
          authenticated
            ? 'This account is not set up as a student.'
            : 'Sign in with your student account to continue.',
        )
      } else if (dashboardResult.status === 'fulfilled') {
        setDashboard(dashboardResult.value)
        setNeedsAuth(false)
      } else {
        const requestError = dashboardResult.reason
        setNeedsAuth(requestError.status === 401)
        setError(
          requestError.status === 401
            ? 'Sign in with your student account to continue.'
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
  }, [authenticated, canUseStudentApis])

  const activePlan = dashboard?.activePlan
  const activeSession = dashboard?.activeSession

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

    try {
      const createdPlan = await createMemorizationPlan(plan)
      setDashboard((current) => ({
        ...current,
        activePlan: {
          planId: createdPlan.planId,
          status: 'IN_PROGRESS',
          direction: plan.direction,
          reciterId: plan.reciterId,
          ayahsPerBlock: plan.ayahsPerBlock,
          blocksPerSession: plan.blocksPerSession,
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
    if (activeSession?.sessionId) {
      navigate(`/memorization/session/${activeSession.sessionId}`)
      return
    }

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

  return (
    <div className="home plan-page">
      <Header />
      <main>
        <section className="plan-workspace" aria-labelledby="start-title">
          <div className="container">
            <div className="plan-workspace__header">
              <span>Set up your learning</span>
              <h1 id="start-title">Start your memorization journey</h1>
              <p>Choose a reciter, pick a starting path, and set a daily rhythm you can keep.</p>
            </div>
          </div>

          <div className="container plan-workspace__inner">
            <aside className="plan-sidebar" aria-label="Your setup steps">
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
                <span>Daily practice</span>
                <strong>{sessionAyahCount} verses</strong>
                <p>
                  {plan.blocksPerSession} short rounds with {plan.ayahsPerBlock} verses each.
                </p>
              </div>
            </aside>

            <div className="plan-panel">
              {isLoading && (
                <div className="plan-state">
                  <LoadingSpinner label="Loading learning setup" />
                </div>
              )}

              {!isLoading && activePlan && (
                <ActivePlanView
                  activePlan={activePlan}
                  activeSession={activeSession}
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

              {error && (
                <p className={`plan-message${error ? ' plan-message--error' : ''}`}>
                  {error}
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
          <legend>Choose the voice you want to learn with</legend>
          <p>Listen to a short preview, then select the reciter who helps you focus.</p>
          <ReciterCarousel
            reciters={reciters}
            selectedReciterId={plan.reciterId}
            onSelect={(reciterId) => onUpdate('reciterId', reciterId)}
          />
        </fieldset>
      )}

      {stepIndex === 1 && (
        <fieldset className="plan-fieldset">
          <legend>Choose where to begin</legend>
          <p>Start from the opening of the mushaf, or begin with the shorter final surahs.</p>
          <div className="direction-options">
            <label className={`direction-option${plan.direction === 'FRONT_TO_BACK' ? ' is-selected' : ''}`}>
              <input
                checked={plan.direction === 'FRONT_TO_BACK'}
                name="direction"
                onChange={() => onUpdate('direction', 'FRONT_TO_BACK')}
                type="radio"
              />
              <strong>Al-Fatihah first</strong>
              <span>Move forward through the mushaf.</span>
            </label>
            <label className={`direction-option${plan.direction === 'BACK_TO_FRONT' ? ' is-selected' : ''}`}>
              <input
                checked={plan.direction === 'BACK_TO_FRONT'}
                name="direction"
                onChange={() => onUpdate('direction', 'BACK_TO_FRONT')}
                type="radio"
              />
              <strong>An-Nas first</strong>
              <span>Begin with shorter surahs and build confidence.</span>
            </label>
          </div>
        </fieldset>
      )}

      {stepIndex === 2 && (
        <fieldset className="plan-fieldset">
          <legend>Set a comfortable daily rhythm</legend>
          <p>Keep each practice small enough to finish with listening, recall, and review.</p>
          <div className="pace-grid">
            <label className="pace-control">
              <span>Verses per round</span>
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
              <span>Rounds each day</span>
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
            <strong>{sessionAyahCount} verses each day</strong>
            <small>
              {selectedReciter?.displayName || selectedReciter?.name} - {formatDirection(plan.direction)}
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
            Continue
          </Button>
        )}
        {isLastStep && (
          <Button disabled={!canCreate} onClick={onCreate}>
            {isSubmitting ? 'Saving...' : 'Start learning'}
          </Button>
        )}
      </div>
    </form>
  )
}

function ReciterCarousel({reciters, selectedReciterId, onSelect}) {
  const [requestedFocusIndex, setRequestedFocusIndex] = useState(0)
  const [hasBrowsed, setHasBrowsed] = useState(false)
  const [playingReciterId, setPlayingReciterId] = useState('')
  const [previewError, setPreviewError] = useState('')
  const audioRef = useRef(null)
  const audioUrlCacheRef = useRef(new Map())

  const selectedIndex = selectedReciterId
    ? reciters.findIndex((reciter) => reciter.id === selectedReciterId)
    : -1
  const lastReciterIndex = Math.max(0, reciters.length - 1)
  const focusedIndex = selectedIndex >= 0 && !hasBrowsed
    ? selectedIndex
    : Math.min(requestedFocusIndex, lastReciterIndex)
  const focusedReciter = reciters[focusedIndex]
  const visibleReciters = [
    {position: 'left', reciter: reciters[focusedIndex - 1]},
    {position: 'center', reciter: focusedReciter},
    {position: 'right', reciter: reciters[focusedIndex + 1]},
  ].filter((item) => item.reciter)

  useEffect(() => () => {
    if (audioRef.current) {
      audioRef.current.pause()
      audioRef.current.src = ''
      audioRef.current = null
    }
  }, [])

  function stopPreview() {
    if (audioRef.current) {
      audioRef.current.pause()
      audioRef.current.currentTime = 0
    }
    setPlayingReciterId('')
  }

  async function handlePreview(reciter) {
    if (!reciter.id) {
      return
    }

    if (playingReciterId === reciter.id) {
      stopPreview()
      return
    }

    setPreviewError('')
    stopPreview()

    try {
      let audioUrl = audioUrlCacheRef.current.get(reciter.id)
      if (!audioUrl) {
        const audio = await getReciterAyahAudio(reciter.id, PREVIEW_AYAH_ID)
        audioUrl = audio.audioUrl
        audioUrlCacheRef.current.set(reciter.id, audioUrl)
      }

      const audio = new Audio(audioUrl)
      audioRef.current = audio
      audio.onended = () => setPlayingReciterId('')
      audio.onerror = () => {
        setPreviewError('Preview is not available for this reciter right now.')
        setPlayingReciterId('')
      }

      await audio.play()
      setPlayingReciterId(reciter.id)
    } catch {
      setPreviewError('Preview is not available for this reciter right now.')
      setPlayingReciterId('')
    }
  }

  function goPrevious() {
    stopPreview()
    setPreviewError('')
    setHasBrowsed(true)
    setRequestedFocusIndex(Math.max(0, focusedIndex - 1))
  }

  function goNext() {
    stopPreview()
    setPreviewError('')
    setHasBrowsed(true)
    setRequestedFocusIndex(Math.min(lastReciterIndex, focusedIndex + 1))
  }

  function focusReciter(position) {
    if (position === 'left') {
      goPrevious()
      return
    }

    if (position === 'right') {
      goNext()
    }
  }

  function handleCardClick(position, reciterId) {
    if (position === 'center') {
      if (reciterId) {
        onSelect(reciterId)
      }
      return
    }

    focusReciter(position)
  }

  function handleCardKeyDown(event, position, reciterId) {
    if (event.key !== 'Enter' && event.key !== ' ') {
      return
    }

    event.preventDefault()
    handleCardClick(position, reciterId)
  }

  return (
    <div className="reciter-browser">
      <div className="reciter-carousel">
        <Button
          className="reciter-carousel__nav reciter-carousel__nav--previous"
          disabled={focusedIndex === 0}
          onClick={goPrevious}
          variant="outline"
          size="small"
          aria-label="Previous reciter"
        >
          <img src={rightArrowIcon} alt="" aria-hidden="true" />
        </Button>

        <div className="reciter-carousel__stage" aria-live="polite">
          {visibleReciters.map(({position, reciter}) => {
            const isSelected = Boolean(selectedReciterId) && selectedReciterId === reciter.id
            const isPlaying = playingReciterId === reciter.id
            const isFocused = position === 'center'
            const reciterName = reciter.displayName || reciter.name

            return (
              <article
                className={`setup-reciter-card setup-reciter-card--${position}${isSelected ? ' is-selected' : ''}`}
                key={reciter.id || reciter.name}
                aria-current={isFocused ? 'true' : undefined}
                aria-label={`${isFocused ? 'Select' : 'Focus'} ${reciterName}`}
                onClick={() => handleCardClick(position, reciter.id)}
                onKeyDown={(event) => handleCardKeyDown(event, position, reciter.id)}
                role="button"
                tabIndex={reciter.id ? 0 : -1}
              >
                <div className="setup-reciter-card__names">
                  <strong>{reciterName}</strong>
                  <span>{reciter.name}</span>
                </div>

                {isFocused && (
                  <button
                    className="setup-reciter-card__preview"
                    disabled={!reciter.id}
                    onClick={(event) => {
                      event.stopPropagation()
                      handlePreview(reciter)
                    }}
                    type="button"
                    aria-label={`${isPlaying ? 'Pause' : 'Play'} preview for ${reciterName}`}
                  >
                    <img src={isPlaying ? pauseAudioIcon : playAudioIcon} alt="" aria-hidden="true" />
                  </button>
                )}
              </article>
            )
          })}
        </div>

        <Button
          className="reciter-carousel__nav reciter-carousel__nav--next"
          disabled={focusedIndex >= reciters.length - 1}
          onClick={goNext}
          variant="outline"
          size="small"
          aria-label="Next reciter"
        >
          <img src={rightArrowIcon} alt="" aria-hidden="true" />
        </Button>
      </div>

      {previewError && <p className="reciter-browser__message">{previewError}</p>}
    </div>
  )
}

function ActivePlanView({activePlan, activeSession, isStartingSession, onStartSession}) {
  const dailyVerses = (activePlan.ayahsPerBlock ?? 5) * (activePlan.blocksPerSession ?? 3)
  const sessionLabel = activeSession ? 'Lesson already created' : 'Ready to start'

  return (
    <div className="active-plan" aria-live="polite">
      <div className="active-plan__header">
        <span className="active-plan__eyebrow" role="status">Your learning setup is ready.</span>
        <h2>Plan details</h2>
        <p>
          Review your memorization path and start your first lesson when you are ready.
        </p>
      </div>

      <dl className="active-plan__metrics">
        <div>
          <dt>Starting point</dt>
          <dd>
            {formatAyahReference(activePlan.currentSurahRank, activePlan.currentAyahRank)}
          </dd>
        </div>
        <div>
          <dt>Path</dt>
          <dd>{formatDirection(activePlan.direction)}</dd>
        </div>
        <div>
          <dt>Daily practice</dt>
          <dd>{dailyVerses} verses</dd>
        </div>
      </dl>

      <div className="active-plan__action">
        <div>
          <span>Next step</span>
          <strong>{sessionLabel}</strong>
        </div>
        <Button disabled={isStartingSession} onClick={onStartSession}>
          {isStartingSession ? 'Opening...' : activeSession ? 'Open lesson' : 'Start next lesson'}
        </Button>
      </div>
    </div>
  )
}

export default MemorizationPlanPage
