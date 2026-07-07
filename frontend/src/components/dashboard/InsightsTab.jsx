import {Link} from 'react-router-dom'
import checkIcon from '../../assets/icons/dashboard-check.svg'
import clockIcon from '../../assets/icons/dashboard-clock.svg'
import fireIcon from '../../assets/icons/dashboard-fire.svg'
import insightIcon from '../../assets/icons/Insight.svg'
import progressIcon from '../../assets/icons/dashboard-progress.svg'
import targetIcon from '../../assets/icons/dashboard-target.svg'
import {formatAyahReference} from '../../lib/quranReferences.js'
import AssetIcon from '../ui/DashboardAssetIcon.jsx'
import Button from '../ui/Button.jsx'
import LoadingSpinner from '../ui/LoadingSpinner.jsx'
import {CircularProgress, NoPlanPanel, PanelHeading} from './DashboardPrimitives.jsx'

const TOTAL_AYAHS = 6236

function InsightsTab({
  activePlan,
  activeSession,
  isPredictionLoading,
  isStartingSession,
  prediction,
  predictionError,
  progress,
  streak,
  onRetryPrediction,
  onStartSession,
}) {
  if (!activePlan) {
    return <NoPlanPanel />
  }

  if (isPredictionLoading && !prediction) {
    return (
      <section className="dashboard-panel dashboard-panel--state" aria-live="polite">
        <LoadingSpinner label="Preparing your insights" />
      </section>
    )
  }

  if (predictionError) {
    const errorCopy = getPredictionErrorCopy(predictionError)

    return (
      <InsightsState
        title={errorCopy.title}
        text={errorCopy.text}
        action={errorCopy.canRetry ? (
          <Button onClick={onRetryPrediction}>Try again</Button>
        ) : (
          <LessonCta
            activeSession={activeSession}
            isStartingSession={isStartingSession}
            onStartSession={onStartSession}
          />
        )}
      />
    )
  }

  if (!prediction) {
    return (
      <section className="dashboard-panel dashboard-panel--state" aria-live="polite">
        <LoadingSpinner label="Preparing your insights" />
      </section>
    )
  }

  const completion = normalizePercent(progress?.completionPct)
  const currentDailyTarget = getCurrentDailyTarget(activePlan)
  const recommendedTarget = prediction.recommendedDailyTarget?.ayahsPerDay ?? 0
  const targetScale = Math.max(1, currentDailyTarget, recommendedTarget)
  const learnedAyahs = progress?.totalMemorized ?? 0
  const remainingAyahs = Math.max(0, progress?.remainingAyahs ?? TOTAL_AYAHS)
  const currentReference = formatAyahReference(activePlan.currentSurahRank, activePlan.currentAyahRank)
  const targetStyle = {
    '--current-target-width': `${Math.round((currentDailyTarget / targetScale) * 100)}%`,
    '--recommended-target-width': `${Math.round((recommendedTarget / targetScale) * 100)}%`,
  }

  return (
    <div className="dashboard-insights">
      <section className="dashboard-panel dashboard-insights__forecast" aria-labelledby="insights-title">
        <div className="dashboard-insights__forecast-main">
          <PanelHeading
            icon={insightIcon}
            title="Insights"
            titleId="insights-title"
            action={<span className="dashboard-badge">{formatConfidence(prediction.confidence)}</span>}
          />
          <span className="dashboard-panel__label">Finish estimate</span>
          <h3>{formatPredictionDate(prediction.estimatedCompletionDate)}</h3>
          <p>{prediction.summary}</p>
          <div className="dashboard-insights__forecast-action">
            <LessonCta
              activeSession={activeSession}
              isStartingSession={isStartingSession}
              onStartSession={onStartSession}
            />
            {prediction.disclaimer && <small>{prediction.disclaimer}</small>}
          </div>
        </div>

        <dl className="dashboard-insights__forecast-metrics">
          <InsightMetric
            label="Time left"
            value={formatDaysRemaining(prediction.estimatedDaysRemaining)}
            note="At your current memorization pace"
            isPrimary
          />
          <InsightMetric
            label="Daily target"
            value={`${recommendedTarget} verses`}
            note={formatTargetAdjustment(currentDailyTarget, recommendedTarget)}
          />
          <InsightMetric
            label="Current place"
            value={currentReference}
            note={`${completion}% memorized`}
          />
        </dl>
      </section>

      <section className="dashboard-insights__signals" aria-label="Learning signals">
        <InsightSignal
          icon={progressIcon}
          title="Pace"
          value={formatInsightLevel(prediction.paceTrend?.level)}
          message={prediction.paceTrend?.message}
        />
        <InsightSignal
          icon={clockIcon}
          title="Risk"
          value={formatInsightLevel(prediction.consistencyRisk?.level)}
          message={prediction.consistencyRisk?.message}
        />
        <ConsistencySignal streak={streak} />
      </section>

      <div className="dashboard-insights__workbench">
        <section className="dashboard-panel dashboard-insights__route" aria-labelledby="insights-route-title">
          <PanelHeading icon={progressIcon} title="Current route" titleId="insights-route-title" />
          <div className="dashboard-insights__route-body">
            <CircularProgress value={completion} />
            <div className="dashboard-insights__route-copy">
              <span className="dashboard-panel__label">Next memorization point</span>
              <h3>{currentReference}</h3>
              <div className="dashboard-insights__meter" aria-label={`${completion}% complete`}>
                <span style={{width: `${completion}%`}} />
              </div>
              <dl>
                <div>
                  <dt>Learned</dt>
                  <dd>{formatNumber(learnedAyahs)}</dd>
                </div>
                <div>
                  <dt>Remaining</dt>
                  <dd>{formatNumber(remainingAyahs)}</dd>
                </div>
              </dl>
            </div>
          </div>
        </section>

        <section className="dashboard-panel dashboard-insights__target" aria-labelledby="insights-target-title">
          <PanelHeading icon={targetIcon} title="Daily adjustment" titleId="insights-target-title" />
          <p>{prediction.recommendedDailyTarget.message}</p>
          <div className="dashboard-insights__target-bars" style={targetStyle}>
            <TargetBar
              label="Current plan"
              value={`${currentDailyTarget} verses`}
              widthVar="--current-target-width"
            />
            <TargetBar
              label="Recommended"
              value={`${recommendedTarget} verses`}
              widthVar="--recommended-target-width"
            />
          </div>
        </section>
      </div>
    </div>
  )
}

function InsightsState({title, text, action}) {
  return (
    <section className="dashboard-panel dashboard-panel--state dashboard-insights__state" aria-live="polite">
      <h1>{title}</h1>
      <p>{text}</p>
      {action}
    </section>
  )
}

function InsightMetric({label, value, note, isPrimary = false}) {
  return (
    <div className={`dashboard-insights__metric${isPrimary ? ' dashboard-insights__metric--primary' : ''}`}>
      <dt>{label}</dt>
      <dd>{value}</dd>
      <span>{note}</span>
    </div>
  )
}

function InsightSignal({icon, title, value, message}) {
  return (
    <section className="dashboard-panel dashboard-insights__signal">
      <PanelHeading icon={icon} title={title} />
      <div className="dashboard-insights__signal-value">
        <strong>{value}</strong>
      </div>
      <p>{message}</p>
    </section>
  )
}

function ConsistencySignal({streak}) {
  return (
    <section className="dashboard-panel dashboard-insights__signal" aria-labelledby="insights-streak-title">
      <PanelHeading icon={fireIcon} title="Consistency" titleId="insights-streak-title" />
      <div className="dashboard-insights__signal-value">
        <strong>{streak?.currentStreak ?? 0}</strong>
        <span>day streak</span>
      </div>
      <div className="dashboard-week dashboard-insights__week" aria-label="Recent streak activity">
        {buildWeek(streak).map((day) => (
          <div className="dashboard-week__day" key={day.label}>
            <span>{day.label}</span>
            <span className={`dashboard-week__marker dashboard-week__marker--${day.state}`}>
              {day.state === 'done' && <img src={checkIcon} alt="" aria-hidden="true" />}
            </span>
          </div>
        ))}
      </div>
    </section>
  )
}

function TargetBar({label, value, widthVar}) {
  return (
    <div className="dashboard-insights__target-row">
      <div>
        <span>{label}</span>
        <strong>{value}</strong>
      </div>
      <div className="dashboard-insights__target-track" aria-hidden="true">
        <span style={{width: `var(${widthVar})`}} />
      </div>
    </div>
  )
}

function LessonCta({activeSession, isStartingSession, onStartSession}) {
  return (
    <Button
      as={activeSession ? Link : 'button'}
      disabled={!activeSession && (isStartingSession || !onStartSession)}
      onClick={activeSession ? undefined : onStartSession}
      to={activeSession ? `/memorization/session/${activeSession.sessionId}` : undefined}
    >
      <AssetIcon src={targetIcon} size={17} />
      {isStartingSession ? 'Opening...' : activeSession ? 'Open lesson' : 'Begin lesson'}
    </Button>
  )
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

function normalizePercent(value) {
  const number = Number(value ?? 0)

  if (!Number.isFinite(number)) {
    return 0
  }

  return Math.max(0, Math.min(100, Math.round(number)))
}

function getCurrentDailyTarget(activePlan) {
  return Number(activePlan?.ayahsPerBlock ?? 0) * Number(activePlan?.blocksPerSession ?? 0)
}

function getPredictionErrorCopy(error) {
  if (error?.status === 422) {
    return {
      title: 'Complete a few lessons first',
      text: 'Insights need completed lessons before they can estimate your pace. Finish a few sessions, then come back for a clearer forecast.',
      canRetry: false,
    }
  }

  if (error?.status === 503) {
    return {
      title: 'Insights are temporarily unavailable',
      text: 'The prediction service did not respond in time. Your progress is safe, and you can try again in a moment.',
      canRetry: true,
    }
  }

  return {
    title: 'We could not prepare your insights',
    text: error?.message ?? 'Something went wrong while loading your prediction.',
    canRetry: true,
  }
}

function formatNumber(value) {
  return new Intl.NumberFormat().format(value)
}

function formatPredictionDate(value) {
  if (!value) {
    return 'Completed'
  }

  const date = /^\d{4}-\d{2}-\d{2}$/.test(value)
    ? new Date(`${value}T00:00:00`)
    : new Date(value)

  if (Number.isNaN(date.getTime())) {
    return 'Estimate pending'
  }

  return new Intl.DateTimeFormat(undefined, {
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  }).format(date)
}

function formatDaysRemaining(value) {
  const days = Number(value ?? 0)

  if (!Number.isFinite(days) || days <= 0) {
    return 'Ready now'
  }

  return days === 1 ? '1 day' : `${formatNumber(days)} days`
}

function formatConfidence(value) {
  return `${formatInsightLevel(value)} confidence`
}

function formatTargetAdjustment(currentTarget, recommendedTarget) {
  const current = Number(currentTarget ?? 0)
  const recommended = Number(recommendedTarget ?? 0)
  const difference = recommended - current

  if (!Number.isFinite(difference) || difference === 0) {
    return 'Keep your current rhythm'
  }

  const absoluteDifference = Math.abs(difference)

  return difference > 0
    ? `Add ${absoluteDifference} verses per day`
    : `Ease by ${absoluteDifference} verses per day`
}

function formatInsightLevel(value) {
  return String(value ?? 'Unknown')
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/\b\w/g, (letter) => letter.toUpperCase())
}

export default InsightsTab
