import {useCallback, useEffect, useMemo, useState} from 'react'
import {Link, useNavigate, useParams} from 'react-router-dom'
import DashboardSidebar from '../components/layout/DashboardSidebar.jsx'
import AssetIcon from '../components/ui/DashboardAssetIcon.jsx'
import Button from '../components/ui/Button.jsx'
import LoadingSpinner from '../components/ui/LoadingSpinner.jsx'
import useLessonAudioSequence from '../hooks/useLessonAudioSequence.js'
import {AUDIO_STATUS} from '../hooks/useAudioPlayer.js'
import {
  advanceSessionBlockPhase,
  completeMemorizationSession,
  getMemorizationSession,
} from '../lib/api.js'
import bookIcon from '../assets/icons/dashboard-book.svg'
import progressIcon from '../assets/icons/dashboard-progress.svg'
import targetIcon from '../assets/icons/dashboard-target.svg'
import verseMarkIcon from '../assets/icons/verse-mark.svg'
import pauseAudioIcon from '../assets/icons/pause_audio.svg'
import playAudioIcon from '../assets/icons/play_audio.svg'

const STEP_ORDER = ['listen', 'recall30', 'recall70']

const stepConfig = {
  listen: {
    label: 'Listen',
    title: 'Listen and follow',
    description: 'Select any ayah to hear it with the reciter chosen in your plan.',
    nextLabel: 'Start recall',
    nextPhase: 'PRACTICE',
  },
  recall30: {
    label: 'Practice',
    title: 'Practice with support',
    description: 'Tap each blank to uncover the ayah. Then choose any word that needs another try.',
    nextLabel: 'Continue practice',
    nextPhase: 'TEST',
    hiddenPercent: 30,
  },
  recall70: {
    label: 'Review',
    title: 'Review from memory',
    description: 'More words are covered now. Reveal them all, then choose any word that needs another try.',
    nextLabel: 'Finish this part',
    nextPhase: 'COMPLETED',
    hiddenPercent: 70,
  },
}

const phaseStepMap = {
  LEARN: 'listen',
  PRACTICE: 'recall30',
  TEST: 'recall70',
}

function SessionLessonPage() {
  const {sessionId} = useParams()
  const navigate = useNavigate()
  const [session, setSession] = useState(null)
  const [currentBlockIndex, setCurrentBlockIndex] = useState(0)
  const [stepId, setStepId] = useState('listen')
  const [revealState, setRevealState] = useState({scope: '', words: {}})
  const [wrongState, setWrongState] = useState({scope: '', words: {}})
  const [isLoading, setIsLoading] = useState(true)
  const [isSaving, setIsSaving] = useState(false)
  const [isReadyToComplete, setIsReadyToComplete] = useState(false)
  const [error, setError] = useState('')

  const currentBlock = session?.blocks?.[currentBlockIndex] ?? null
  const {
    canPlaySequence: hasPlayableSequence,
    error: audioError,
    playAyah,
    startSequencePlayback,
    status: sequenceStatus,
    stopPlayback: cancelPlayback,
    toggleSequencePlayback,
  } = useLessonAudioSequence(currentBlock?.ayahViews ?? [])
  const currentStep = stepConfig[stepId]
  const isRecallStep = Boolean(currentStep?.hiddenPercent)
  const recallScope = `${currentBlock?.blockId ?? 'none'}:${stepId}`

  const ayahWordGroups = useMemo(() => {
    return (currentBlock?.ayahViews ?? []).map((ayah, ayahIndex) => ({
      ayah,
      words: splitWords(ayah.ayahContent).map((word, wordIndex) => ({
        key: `${ayahIndex}:${wordIndex}`,
        text: word,
      })),
    }))
  }, [currentBlock])

  const wordKeys = useMemo(() => {
    return ayahWordGroups.flatMap((group) => group.words.map((word) => word.key))
  }, [ayahWordGroups])

  const initialRevealedWords = useMemo(() => {
    if (!isRecallStep) {
      return {}
    }

    return createInitialRevealMap(ayahWordGroups, currentStep.hiddenPercent)
  }, [ayahWordGroups, currentStep.hiddenPercent, isRecallStep])

  const revealedWords = useMemo(() => {
    if (!isRecallStep) {
      return {}
    }

    return revealState.scope === recallScope
      ? {...initialRevealedWords, ...revealState.words}
      : initialRevealedWords
  }, [initialRevealedWords, isRecallStep, recallScope, revealState])

  const wrongWords = useMemo(() => {
    if (!isRecallStep || wrongState.scope !== recallScope) {
      return {}
    }

    return wrongState.words
  }, [isRecallStep, recallScope, wrongState])

  const allWordsRevealed = wordKeys.length === 0 || wordKeys.every((key) => revealedWords[key])
  const hasWrongMarks = Object.values(wrongWords).some(Boolean)
  const canMoveNext = !isSaving && (
    isReadyToComplete || !isRecallStep || allWordsRevealed
  )
  const canPlaySequence = stepId === 'listen' && hasPlayableSequence
  const sequenceButtonLabel = sequenceStatus === AUDIO_STATUS.PLAYING
    ? 'Pause lesson recitation'
    : sequenceStatus === AUDIO_STATUS.PAUSED
      ? 'Resume lesson recitation'
      : 'Play lesson recitation'

  const hydrateSession = useCallback((payload) => {
    if (payload.status === 'FINISHED') {
      navigate('/dashboard', {replace: true})
      return
    }

    if (!hasSessionBlocks(payload)) {
      throw new Error('This lesson is not ready yet. Open a new lesson from the dashboard.')
    }

    const position = getSessionPosition(payload)

    if (position.isComplete) {
      setSession(payload)
      setCurrentBlockIndex(Math.max(0, payload.blocks.length - 1))
      setStepId('recall70')
      setIsReadyToComplete(true)
      setError('')
      return
    }

    setSession(payload)
    setCurrentBlockIndex(position.blockIndex)
    setStepId(position.stepId)
    setIsReadyToComplete(false)
    setError('')
  }, [navigate])

  const loadSession = useCallback(async () => {
    setIsLoading(true)
    setError('')

    try {
      const payload = await getMemorizationSession(sessionId)
      hydrateSession(payload)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setIsLoading(false)
    }
  }, [hydrateSession, sessionId])

  useEffect(() => {
    let isMounted = true

    async function loadInitialSession() {
      setIsLoading(true)
      setError('')

      try {
        const payload = await getMemorizationSession(sessionId)

        if (!isMounted) {
          return
        }

        hydrateSession(payload)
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

    loadInitialSession()

    return () => {
      isMounted = false
      cancelPlayback({updateState: false})
    }
  }, [cancelPlayback, hydrateSession, sessionId])

  useEffect(() => {
    if (currentBlock && stepId === 'listen') {
      const timer = window.setTimeout(() => {
        void startSequencePlayback({autoplay: true})
      }, 0)

      return () => {
        window.clearTimeout(timer)
        cancelPlayback({updateState: false})
      }
    }
  }, [cancelPlayback, currentBlock, startSequencePlayback, stepId])

  function updateSessionBlock(updatedBlock) {
    setSession((current) => ({
      ...current,
      blocks: current.blocks.map((block) => (
        block.blockId === updatedBlock.blockId ? updatedBlock : block
      )),
    }))
  }

  function restartRecallStep() {
    setRevealState({scope: recallScope, words: {}})
    setWrongState({scope: recallScope, words: {}})
  }

  async function completeLesson(completedSession = session) {
    cancelPlayback()
    await completeMemorizationSession(completedSession.sessionId)
    navigate('/dashboard', {replace: true})
  }

  async function handleNext() {
    if (!session || !currentStep || !canMoveNext) {
      return
    }

    setIsSaving(true)
    setError('')

    try {
      if (isRecallStep && allWordsRevealed && hasWrongMarks) {
        restartRecallStep()
        return
      }

      if (isReadyToComplete) {
        await completeLesson()
        return
      }

      if (!currentBlock) {
        return
      }

      const updatedBlock = await advanceSessionBlockPhase(
        session.sessionId,
        currentBlock.blockId,
        currentStep.nextPhase,
      )

      updateSessionBlock(updatedBlock)

      if (stepId === 'listen') {
        cancelPlayback()
        setStepId('recall30')
        return
      }

      if (stepId === 'recall30') {
        cancelPlayback()
        setStepId('recall70')
        return
      }

      if (updatedBlock.isLastBlock) {
        const refreshedSession = await getMemorizationSession(session.sessionId)

        if (!hasSessionBlocks(refreshedSession)) {
          throw new Error('The lesson parts were not returned by the server. Please reopen the lesson and try again.')
        }

        if (!refreshedSession.blocks.every((block) => block.phase === 'COMPLETED')) {
          setSession(refreshedSession)
          throw new Error('Finish every part before completing the lesson.')
        }

        setSession(refreshedSession)
        setCurrentBlockIndex(Math.max(0, refreshedSession.blocks.length - 1))
        setIsReadyToComplete(true)
        await completeLesson(refreshedSession)
        return
      }

      const nextBlockIndex = currentBlockIndex + 1
      const nextBlock = session.blocks[nextBlockIndex]
      cancelPlayback()
      setCurrentBlockIndex(nextBlockIndex)
      setStepId(phaseStepMap[nextBlock?.phase] ?? 'listen')
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setIsSaving(false)
    }
  }

  function handleWordClick(wordKey) {
    if (!isRecallStep) {
      return
    }

    if (!revealedWords[wordKey]) {
      setRevealState((current) => ({
        scope: recallScope,
        words: {
          ...(current.scope === recallScope ? current.words : {}),
          [wordKey]: true,
        },
      }))
      return
    }

    if (allWordsRevealed) {
      setWrongState((current) => ({
        scope: recallScope,
        words: {
          ...(current.scope === recallScope ? current.words : {}),
          [wordKey]: !(current.scope === recallScope && current.words[wordKey]),
        },
      }))
    }
  }

  function renderLessonPage(content) {
    return (
      <div className="student-dashboard">
        <DashboardSidebar activeTab="lesson" lessonTo={`/memorization/session/${sessionId}`} />
        <main className="session-workspace">
          {content}
        </main>
      </div>
    )
  }

  if (isLoading) {
    return renderLessonPage(
      <section className="dashboard-panel dashboard-panel--state" aria-live="polite">
        <LoadingSpinner label="Opening your lesson" />
      </section>,
    )
  }

  if (error && !session) {
    return renderLessonPage(
      <section className="dashboard-panel dashboard-panel--state" aria-live="polite">
        <h1>We could not open this lesson</h1>
        <p>{error}</p>
        <div className="session-state__actions">
          <Button onClick={loadSession}>Try again</Button>
          <Button as={Link} to="/dashboard" variant="outline">Dashboard</Button>
        </div>
      </section>,
    )
  }

  return renderLessonPage(
    <>
      <header className="session-header">
        <div>
          <div className="session-header__title-row">
            <span className="dashboard-panel__label">Current lesson</span>
            <h1>{getBlockTitle(currentBlock)}</h1>
          </div>
          <p>Complete each part with listening, practice, and review.</p>
        </div>
      </header>

      <nav className="session-block-tabs" aria-label="Lesson parts">
        {(session?.blocks ?? []).map((block, index) => {
          const state = getBlockTabState(block, index, currentBlockIndex)

          return (
            <button
              className={`session-block-tab session-block-tab--${state}`}
              disabled
              key={block.blockId}
              type="button"
            >
              <span>Part {index + 1}</span>
              <small>{formatPhase(block.phase)}</small>
            </button>
          )
        })}
      </nav>

      <section className="session-layout">
        <aside className="session-stepper dashboard-panel" aria-label="Lesson steps">
          {STEP_ORDER.map((step, index) => (
            <div
              className={`session-stepper__item${step === stepId ? ' is-active' : ''}${isStepComplete(stepId, step) ? ' is-complete' : ''}`}
              key={step}
            >
              <span>{index + 1}</span>
              <div>
                <strong>{stepConfig[step].label}</strong>
                <small>{index === 0 ? 'Listen' : 'Practice'}</small>
              </div>
            </div>
          ))}
        </aside>

        <section className="session-panel dashboard-panel" aria-labelledby="session-step-title">
          <div className="session-panel__heading">
            <div>
              <AssetIcon src={getStepIcon(stepId)} />
              <h2 id="session-step-title">{currentStep.title}</h2>
            </div>
            <div className="session-panel__heading-actions">
              {stepId === 'listen' && (
                <Button
                  aria-label={sequenceButtonLabel}
                  className="session-sequence-button"
                  disabled={!canPlaySequence}
                  onClick={toggleSequencePlayback}
                  size="small"
                  title={sequenceButtonLabel}
                  variant="outline"
                >
                  <img
                    alt=""
                    aria-hidden="true"
                    src={sequenceStatus === AUDIO_STATUS.PLAYING ? pauseAudioIcon : playAudioIcon}
                  />
                </Button>
              )}
              <span className="dashboard-badge">{currentStep.label}</span>
            </div>
          </div>
          <p className="session-panel__intro">{currentStep.description}</p>

          {audioError && <p className="session-message" role="status">{audioError}</p>}
          {error && <p className="session-message" role="alert">{error}</p>}

          {stepId === 'listen' ? (
            <AyahListenList ayahs={currentBlock?.ayahViews ?? []} onPlay={playAyah} />
          ) : (
            <RecallBoard
              allWordsRevealed={allWordsRevealed}
              groups={ayahWordGroups}
              onWordClick={handleWordClick}
              revealedWords={revealedWords}
              wrongWords={wrongWords}
            />
          )}

          <div className="session-panel__footer">
            {(isReadyToComplete || isRecallStep) && (
              <span>
                {isReadyToComplete
                  ? 'All parts are complete. Finish the lesson to save your progress.'
                  : hasWrongMarks
                    ? 'Practice this step again, then continue when it feels clear.'
                  : allWordsRevealed
                  ? 'Choose any word that needs more practice, or continue when you are ready.'
                  : 'Reveal every blank to continue.'}
              </span>
            )}
            <Button disabled={!canMoveNext} onClick={handleNext}>
              {isSaving
                ? 'Saving...'
                : hasWrongMarks
                  ? 'Practice again'
                  : isReadyToComplete
                    ? 'Finish lesson'
                    : currentStep.nextLabel}
            </Button>
          </div>
        </section>
      </section>
    </>,
  )
}

function AyahListenList({ayahs, onPlay}) {
  return (
    <div className="session-ayah-list">
      {ayahs.map((ayah, index) => {
        const ayahRank = getAyahRank(ayah) ?? index + 1
        const audioLabel = ayah.audioUrl
          ? `Play ayah ${ayahRank} from ${ayah.surahName}`
          : `Audio unavailable for ayah ${ayahRank} from ${ayah.surahName}`

        return (
          <button
            aria-label={audioLabel}
            className="session-ayah-card"
            key={`${ayah.surahName}-${index}`}
            type="button"
            onClick={() => onPlay(index)}
          >
            <p dir="rtl" lang="ar">
              {ayah.ayahContent}
              <VerseMark value={ayahRank} />
            </p>
            {!ayah.audioUrl && <small>Audio unavailable</small>}
          </button>
        )
      })}
    </div>
  )
}

function RecallBoard({allWordsRevealed, groups, onWordClick, revealedWords, wrongWords}) {
  return (
    <div className="session-recall-board">
      {groups.map((group, ayahIndex) => (
        <div className="session-recall-ayah" key={`${group.ayah.surahName}-${ayahIndex}`}>
          <p dir="rtl" lang="ar">
            {group.words.map((word) => {
              const isRevealed = Boolean(revealedWords[word.key])
              const isWrong = Boolean(wrongWords[word.key])

              return (
                <button
                  className={`session-word${isRevealed ? ' is-revealed' : ''}${isWrong ? ' is-wrong' : ''}`}
                  key={word.key}
                  type="button"
                  aria-pressed={isWrong}
                  onClick={() => onWordClick(word.key)}
                >
                  {isRevealed ? word.text : '____'}
                </button>
              )
            })}
            <VerseMark value={getAyahRank(group.ayah)} />
          </p>
        </div>
      ))}
      {allWordsRevealed && (
        <p className="session-recall-board__hint">
          Select any word that needs more practice.
        </p>
      )}
    </div>
  )
}

function getSessionPosition(session) {
  const blocks = Array.isArray(session?.blocks) ? session.blocks : []
  const blockIndex = blocks.findIndex((block) => block.phase !== 'COMPLETED')

  if (blockIndex === -1) {
    return {isComplete: true, blockIndex: 0, stepId: 'listen'}
  }

  return {
    isComplete: false,
    blockIndex,
    stepId: phaseStepMap[blocks[blockIndex].phase] ?? 'listen',
  }
}

function hasSessionBlocks(session) {
  return Array.isArray(session?.blocks) && session.blocks.length > 0
}

function splitWords(content) {
  return String(content ?? '')
    .trim()
    .split(/\s+/)
    .filter(Boolean)
}

function createInitialRevealMap(ayahWordGroups, hiddenPercent) {
  if (!ayahWordGroups.length) {
    return {}
  }

  const revealMap = {}

  ayahWordGroups.forEach((group) => {
    const hiddenIndexes = pickDistributedHiddenIndexes(group.words.length, hiddenPercent)

    group.words.forEach((word, index) => {
      revealMap[word.key] = !hiddenIndexes.has(index)
    })
  })

  return revealMap
}

function pickDistributedHiddenIndexes(wordCount, hiddenPercent) {
  if (wordCount === 0) {
    return new Set()
  }

  const hiddenCount = Math.max(
    1,
    Math.min(wordCount, Math.round(wordCount * (hiddenPercent / 100))),
  )

  if (hiddenCount > Math.ceil(wordCount / 2)) {
    return pickDenseHiddenIndexes(wordCount, hiddenCount)
  }

  const hiddenIndexes = new Set()
  const step = wordCount / hiddenCount

  for (let index = 0; index < hiddenCount; index += 1) {
    const preferredIndex = Math.min(wordCount - 1, Math.floor((index + 0.5) * step))
    hiddenIndexes.add(findAvailableWordIndex(preferredIndex, wordCount, hiddenIndexes))
  }

  return hiddenIndexes
}

function pickDenseHiddenIndexes(wordCount, hiddenCount) {
  const visibleCount = wordCount - hiddenCount
  const hiddenIndexes = new Set()

  if (visibleCount === 0) {
    for (let index = 0; index < wordCount; index += 1) {
      hiddenIndexes.add(index)
    }

    return hiddenIndexes
  }

  const gapCount = visibleCount + 1
  const baseHiddenPerGap = Math.floor(hiddenCount / gapCount)
  const extraHidden = hiddenCount % gapCount
  let wordIndex = 0

  for (let gapIndex = 0; gapIndex < gapCount; gapIndex += 1) {
    const hiddenInGap = baseHiddenPerGap + (gapIndex < extraHidden ? 1 : 0)

    for (let hiddenIndex = 0; hiddenIndex < hiddenInGap; hiddenIndex += 1) {
      hiddenIndexes.add(wordIndex)
      wordIndex += 1
    }

    wordIndex += 1
  }

  return hiddenIndexes
}

function findAvailableWordIndex(preferredIndex, wordCount, usedIndexes) {
  const spacedIndex = findNearestIndex(preferredIndex, wordCount, usedIndexes, true)
  return spacedIndex ?? findNearestIndex(preferredIndex, wordCount, usedIndexes, false) ?? preferredIndex
}

function findNearestIndex(preferredIndex, wordCount, usedIndexes, requireSpacing) {
  for (let distance = 0; distance < wordCount; distance += 1) {
    const candidates = distance === 0
      ? [preferredIndex]
      : [preferredIndex - distance, preferredIndex + distance]

    const availableIndex = candidates.find((candidate) => (
      candidate >= 0
        && candidate < wordCount
        && !usedIndexes.has(candidate)
        && (!requireSpacing || isSpacedFromUsedIndexes(candidate, usedIndexes))
    ))

    if (availableIndex !== undefined) {
      return availableIndex
    }
  }

  return null
}

function isSpacedFromUsedIndexes(index, usedIndexes) {
  return !usedIndexes.has(index - 1) && !usedIndexes.has(index + 1)
}

function getBlockTitle(block) {
  const ayahs = block?.ayahViews ?? []
  const first = ayahs[0]?.surahName
  const last = ayahs[ayahs.length - 1]?.surahName

  if (!first) {
    return 'Lesson part'
  }

  return first === last || !last ? first : `${first} to ${last}`
}

function VerseMark({value}) {
  const number = Number(value ?? NaN)

  if (!Number.isFinite(number) || number <= 0) {
    return null
  }

  return (
    <span
      aria-label={`Ayah ${number}`}
      className="session-verse-mark"
      role="img"
      style={{backgroundImage: `url(${verseMarkIcon})`}}
    >
      <span>{formatArabicNumber(number)}</span>
    </span>
  )
}

function getAyahRank(ayah) {
  return ayah?.rankInSurah ?? ayah?.ayahRankInSurah ?? ayah?.ayahRank ?? ayah?.rank ?? null
}

function formatArabicNumber(value) {
  return String(value)
}

function getBlockTabState(block, index, currentBlockIndex) {
  if (block.phase === 'COMPLETED') {
    return 'complete'
  }

  if (index === currentBlockIndex) {
    return 'active'
  }

  return 'locked'
}

function isStepComplete(currentStepId, step) {
  return STEP_ORDER.indexOf(step) < STEP_ORDER.indexOf(currentStepId)
}

function getStepIcon(stepId) {
  if (stepId === 'listen') {
    return bookIcon
  }

  return stepId === 'recall30' ? progressIcon : targetIcon
}

function formatPhase(phase) {
  if (phase === 'PRACTICE') {
    return 'Recall'
  }

  if (phase === 'TEST') {
    return 'Review'
  }

  if (phase === 'COMPLETED') {
    return 'Done'
  }

  return 'Listen'
}

export default SessionLessonPage
