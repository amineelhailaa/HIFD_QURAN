import {useState} from 'react'
import targetIcon from '../../assets/icons/dashboard-target.svg'
import {formatAyahReference} from '../../lib/quranReferences.js'
import Button from '../ui/Button.jsx'
import {NoPlanPanel, PanelHeading} from './DashboardPrimitives.jsx'

function PlanTab({
  activePlan,
  progress,
  reciters,
  isUpdating,
  currentAction,
  notice,
  error,
  onSaveSettings,
  onResetPlan,
  onArchivePlan,
}) {
  const [isEditing, setIsEditing] = useState(false)
  const [draft, setDraft] = useState(() => createPlanSettingsDraft(activePlan))

  if (!activePlan) {
    return <NoPlanPanel />
  }

  const completion = normalizePercent(progress?.completionPct)
  const savedSettings = createPlanSettingsDraft(activePlan)
  const dailyVerses = savedSettings.ayahsPerBlock * savedSettings.blocksPerSession
  const draftDailyVerses = draft.ayahsPerBlock * draft.blocksPerSession
  const selectedReciter = reciters.find((reciter) => reciter.id === savedSettings.reciterId)
  const canSave = Boolean(draft.reciterId)
    && (draft.reciterId !== savedSettings.reciterId
      || draft.ayahsPerBlock !== savedSettings.ayahsPerBlock
      || draft.blocksPerSession !== savedSettings.blocksPerSession)
    && !isUpdating

  async function handleSave() {
    const wasSaved = await onSaveSettings(draft)
    if (wasSaved) {
      setIsEditing(false)
    }
  }

  function updateDraft(field, value) {
    setDraft((current) => ({
      ...current,
      [field]: value,
    }))
  }

  function handleCancel() {
    setDraft(savedSettings)
    setIsEditing(false)
  }

  return (
    <section className="dashboard-panel dashboard-plan-tab" aria-labelledby="plan-tab-title">
      <PanelHeading
        icon={targetIcon}
        title="Plan"
        titleId="plan-tab-title"
        action={!isEditing && (
          <button
            className="dashboard-text-action"
            type="button"
            onClick={() => {
              setDraft(createPlanSettingsDraft(activePlan))
              setIsEditing(true)
            }}
          >
            Edit plan
          </button>
        )}
      />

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
          <strong>{formatAyahReference(activePlan.currentSurahRank, activePlan.currentAyahRank)}</strong>
        </div>
        <div>
          <span>Learned</span>
          <strong>{completion}%</strong>
        </div>
        <div>
          <span>Verses learned</span>
          <strong>{formatNumber(progress?.totalMemorized ?? 0)}</strong>
        </div>
        <div>
          <span>Daily practice</span>
          <strong>{dailyVerses} verses</strong>
        </div>
      </div>

      <div className="dashboard-plan-tab__meter" aria-label={`${completion}% complete`}>
        <span style={{width: `${completion}%`}} />
      </div>

      <div className="dashboard-plan-tab__settings">
        <div className="dashboard-plan-tab__settings-heading">
          <div>
            <span className="dashboard-panel__label">Editable settings</span>
            <h3>{isEditing ? 'Adjust your daily setup' : 'Daily setup'}</h3>
            <p>Path and progress stay locked. These settings shape your recitation voice and future lesson size.</p>
          </div>
          {!isEditing && <strong>{selectedReciter?.displayName || selectedReciter?.name || 'Selected reciter'}</strong>}
        </div>

        {isEditing ? (
          <div className="dashboard-plan-tab__edit-grid">
            <label>
              <span>Reciter</span>
              <select
                disabled={!reciters.length || isUpdating}
                onChange={(event) => updateDraft('reciterId', event.target.value)}
                value={draft.reciterId}
              >
                {!draft.reciterId && <option value="">Choose reciter</option>}
                {reciters.map((reciter) => (
                  <option key={reciter.id || reciter.name} value={reciter.id}>
                    {reciter.displayName || reciter.name}
                  </option>
                ))}
              </select>
            </label>
            <label>
              <span>Verses per round</span>
              <input
                disabled={isUpdating}
                max="20"
                min="1"
                onChange={(event) => updateDraft('ayahsPerBlock', Number(event.target.value))}
                type="range"
                value={draft.ayahsPerBlock}
              />
              <strong>{draft.ayahsPerBlock}</strong>
            </label>
            <label>
              <span>Rounds each day</span>
              <input
                disabled={isUpdating}
                max="10"
                min="1"
                onChange={(event) => updateDraft('blocksPerSession', Number(event.target.value))}
                type="range"
                value={draft.blocksPerSession}
              />
              <strong>{draft.blocksPerSession}</strong>
            </label>
            <div className="dashboard-plan-tab__daily-total">
              <span>Daily practice</span>
              <strong>{draftDailyVerses} verses per day</strong>
            </div>
          </div>
        ) : (
          <dl className="dashboard-plan-tab__settings-list">
            <div>
              <dt>Reciter</dt>
              <dd>{selectedReciter?.displayName || selectedReciter?.name || 'Selected reciter'}</dd>
            </div>
            <div>
              <dt>Verses per round</dt>
              <dd>{savedSettings.ayahsPerBlock}</dd>
            </div>
            <div>
              <dt>Rounds each day</dt>
              <dd>{savedSettings.blocksPerSession}</dd>
            </div>
          </dl>
        )}
      </div>

      <div className="dashboard-plan-tab__actions" aria-label="Plan options">
        {isEditing && (
          <>
            <Button disabled={!canSave} onClick={handleSave}>
              {currentAction === 'settings' ? 'Saving...' : 'Save changes'}
            </Button>
            <Button disabled={isUpdating} onClick={handleCancel} variant="outline">Cancel</Button>
          </>
        )}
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

function createPlanSettingsDraft(activePlan) {
  return {
    reciterId: activePlan?.reciterId ?? '',
    ayahsPerBlock: activePlan?.ayahsPerBlock ?? 5,
    blocksPerSession: activePlan?.blocksPerSession ?? 3,
  }
}

function normalizePercent(value) {
  const number = Number(value ?? 0)

  if (!Number.isFinite(number)) {
    return 0
  }

  return Math.max(0, Math.min(100, Math.round(number)))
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

export default PlanTab
