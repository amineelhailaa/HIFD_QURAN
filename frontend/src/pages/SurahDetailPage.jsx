import {useCallback, useEffect, useMemo, useRef, useState} from 'react'
import {Link, useParams} from 'react-router-dom'
import Footer from '../components/layout/Footer.jsx'
import Header from '../components/layout/Header.jsx'
import Button from '../components/ui/Button.jsx'
import useAudioPlayer, {AUDIO_STATUS} from '../hooks/useAudioPlayer.js'
import useSequentialAudioPlayer from '../hooks/useSequentialAudioPlayer.js'
import {getReciterAyahAudio, getSurahDetails, listReciters} from '../lib/api.js'
import {getSurahName, SURAH_AYAH_COUNTS} from '../lib/quranReferences.js'
import pauseAudioIcon from '../assets/icons/pause_audio.svg'
import playAudioIcon from '../assets/icons/play_audio.svg'
import verseMarkIcon from '../assets/icons/verse-mark.svg'

const AYAH_PAGE_SIZE = 12
const SKELETON_CARD_COUNT = 4

function SurahDetailPage() {
  const {surahRank} = useParams()
  const rank = Number(surahRank)

  return <SurahDetailContent key={surahRank} rank={rank} />
}

function SurahDetailContent({rank}) {
  const hasValidRank = Number.isInteger(rank) && rank >= 1 && rank <= 114
  const [surah, setSurah] = useState(null)
  const [ayahs, setAyahs] = useState([])
  const [pageInfo, setPageInfo] = useState({nextPage: 0, totalPages: null})
  const [isInitialLoading, setIsInitialLoading] = useState(hasValidRank)
  const [isPageLoading, setIsPageLoading] = useState(false)
  const [error, setError] = useState(hasValidRank ? '' : 'Surah not found.')
  const audioReciterRef = useRef(null)
  const sentinelRef = useRef(null)
  const activeRankRef = useRef(rank)
  const ayahsRef = useRef([])
  const pageInfoRef = useRef({nextPage: 0, totalPages: null})
  const pageLoadRef = useRef({loading: false, pages: new Set()})
  const {
    activeKey: audioActiveKey,
    beginRequest: beginAudioRequest,
    clearError: clearAudioError,
    error: audioError,
    fail: failAudioRequest,
    isCurrentRequest: isCurrentAudioRequest,
    playUrl: playAudioUrl,
    status: audioStatus,
    stop: stopSingleAyahPlayback,
  } = useAudioPlayer()

  const hasMoreAyahs = pageInfo.totalPages === null || pageInfo.nextPage < pageInfo.totalPages
  const applySurahResponse = useCallback((response, pageNumber, replace) => {
    const ayahPage = response?.ayahs ?? {}
    const nextAyahs = normalizeAyahs(ayahPage.content)
    const currentPage = Number(ayahPage.page ?? pageNumber)
    const nextPageInfo = {
      nextPage: currentPage + 1,
      totalPages: Number(ayahPage.totalPages ?? currentPage + 1),
    }

    setSurah(normalizeSurah(response?.surah, rank))
    ayahsRef.current = replace ? nextAyahs : mergeAyahs(ayahsRef.current, nextAyahs)
    setAyahs(ayahsRef.current)
    pageInfoRef.current = nextPageInfo
    setPageInfo(nextPageInfo)
    pageLoadRef.current.pages.add(pageNumber)
  }, [rank])

  const waitForPageLoad = useCallback(async () => {
    while (pageLoadRef.current.loading) {
      await wait(80)
    }
  }, [])

  const loadAyahPage = useCallback(async (pageNumber, {replace = false} = {}) => {
    if (!hasValidRank || pageLoadRef.current.loading || (!replace && pageLoadRef.current.pages.has(pageNumber))) {
      return
    }

    pageLoadRef.current.loading = true
    setError('')
    clearAudioError()

    if (pageNumber === 0) {
      setIsInitialLoading(true)
    } else {
      setIsPageLoading(true)
    }

    try {
      const response = await getSurahDetails(rank, {page: pageNumber, size: AYAH_PAGE_SIZE})

      if (activeRankRef.current !== rank) {
        return
      }

      if (replace) {
        pageLoadRef.current.pages = new Set()
      }

      applySurahResponse(response, pageNumber, replace)
    } catch (requestError) {
      if (activeRankRef.current === rank) {
        setError(requestError.message)
      }
    } finally {
      pageLoadRef.current.loading = false

      if (activeRankRef.current === rank) {
        setIsInitialLoading(false)
        setIsPageLoading(false)
      }
    }
  }, [applySurahResponse, clearAudioError, hasValidRank, rank])

  const loadSequenceAyahPage = useCallback(async (pageNumber) => {
    if (!hasValidRank || pageLoadRef.current.pages.has(pageNumber)) {
      return ayahsRef.current
    }

    await waitForPageLoad()

    if (pageLoadRef.current.pages.has(pageNumber)) {
      return ayahsRef.current
    }

    pageLoadRef.current.loading = true
    setIsPageLoading(true)

    try {
      const response = await getSurahDetails(rank, {page: pageNumber, size: AYAH_PAGE_SIZE})

      if (activeRankRef.current === rank) {
        applySurahResponse(response, pageNumber, false)
      }
    } finally {
      pageLoadRef.current.loading = false

      if (activeRankRef.current === rank) {
        setIsPageLoading(false)
      }
    }

    return ayahsRef.current
  }, [applySurahResponse, hasValidRank, rank, waitForPageLoad])

  const ensureAyahForSequence = useCallback(async (ayahIndex) => {
    while (ayahIndex >= ayahsRef.current.length) {
      const currentPageInfo = pageInfoRef.current
      const hasAnotherPage = currentPageInfo.totalPages === null
        || currentPageInfo.nextPage < currentPageInfo.totalPages

      if (!hasAnotherPage) {
        return null
      }

      await loadSequenceAyahPage(currentPageInfo.nextPage)
    }

    return ayahsRef.current[ayahIndex] ?? null
  }, [loadSequenceAyahPage])

  const resolveSequenceAyah = useCallback(async (ayahIndex) => {
    const ayah = await ensureAyahForSequence(ayahIndex)

    if (!ayah) {
      return null
    }

    return {
      index: ayahIndex,
      item: ayah,
    }
  }, [ensureAyahForSequence])

  const resolveSequenceAudioUrl = useCallback(async (ayah) => {
    const reciter = await resolveAudioReciter(audioReciterRef)
    const audioResponse = await getReciterAyahAudio(reciter.id, ayah.id)
    return audioResponse?.audioUrl
  }, [])

  const getSequenceAyahKey = useCallback((ayah) => ayah.id, [])

  const {
    activeKey: sequencePlayingAyahId,
    error: sequenceError,
    start: startSequencePlayback,
    status: sequenceStatus,
    stop: stopSurahSequence,
    toggle: toggleSequencePlayback,
  } = useSequentialAudioPlayer({
    getKey: getSequenceAyahKey,
    resolveAudioUrl: resolveSequenceAudioUrl,
    resolveItem: resolveSequenceAyah,
    unavailableMessage: 'Audio is not available for this ayah.',
  })

  const canPlaySurah = hasValidRank && ayahs.length > 0
  const sequenceButtonLabel = sequenceStatus === AUDIO_STATUS.PLAYING
    ? 'Pause Surah recitation'
    : sequenceStatus === AUDIO_STATUS.PAUSED
      ? 'Resume Surah recitation'
      : 'Play Surah recitation'
  const playingAyahId = (
    audioStatus === AUDIO_STATUS.LOADING
    || audioStatus === AUDIO_STATUS.PLAYING
  )
    ? audioActiveKey
    : sequencePlayingAyahId

  useEffect(() => {
    activeRankRef.current = rank

    if (!hasValidRank) {
      return
    }

    let isActive = true

    async function loadInitialAyahs() {
      pageLoadRef.current.loading = true

      try {
        const response = await getSurahDetails(rank, {page: 0, size: AYAH_PAGE_SIZE})

        if (isActive && activeRankRef.current === rank) {
          applySurahResponse(response, 0, true)
        }
      } catch (requestError) {
        if (isActive && activeRankRef.current === rank) {
          setError(requestError.message)
        }
      } finally {
        pageLoadRef.current.loading = false

        if (isActive && activeRankRef.current === rank) {
          setIsInitialLoading(false)
        }
      }
    }

    loadInitialAyahs()

    return () => {
      isActive = false
    }
  }, [applySurahResponse, hasValidRank, rank])

  useEffect(() => {
    if (!sentinelRef.current || isInitialLoading || isPageLoading || error || !hasMoreAyahs) {
      return undefined
    }

    const observer = new IntersectionObserver((entries) => {
      if (entries[0]?.isIntersecting) {
        loadAyahPage(pageInfo.nextPage)
      }
    }, {rootMargin: '80px 0px'})

    observer.observe(sentinelRef.current)

    return () => observer.disconnect()
  }, [error, hasMoreAyahs, isInitialLoading, isPageLoading, loadAyahPage, pageInfo.nextPage])

  useEffect(() => () => {
    stopSurahSequence({updateState: false})
  }, [stopSurahSequence])

  const fallbackSurah = useMemo(() => normalizeSurah(null, rank), [rank])
  const visibleSurah = surah ?? fallbackSurah

  const playAyah = useCallback(async (ayah) => {
    stopSurahSequence({clearError: true})

    if (!ayah?.id) {
      const requestId = beginAudioRequest()
      failAudioRequest(requestId, 'Audio is not available for this ayah.')
      return
    }

    const requestId = beginAudioRequest({key: ayah.id})

    try {
      const reciter = await resolveAudioReciter(audioReciterRef)

      if (!isCurrentAudioRequest(requestId)) {
        return
      }

      const audioResponse = await getReciterAyahAudio(reciter.id, ayah.id)

      if (!isCurrentAudioRequest(requestId)) {
        return
      }

      const audioUrl = audioResponse?.audioUrl
      if (!audioUrl) {
        throw new Error('Audio is not available for this ayah.')
      }

      await playAudioUrl({
        key: ayah.id,
        requestId,
        url: audioUrl,
      })
    } catch (requestError) {
      failAudioRequest(requestId, requestError.message)
    }
  }, [beginAudioRequest, failAudioRequest, isCurrentAudioRequest, playAudioUrl, stopSurahSequence])

  const toggleSurahSequence = useCallback(() => {
    if (sequenceStatus !== AUDIO_STATUS.PLAYING && sequenceStatus !== AUDIO_STATUS.PAUSED) {
      stopSingleAyahPlayback({clearError: true})
      void startSequencePlayback()
      return
    }

    toggleSequencePlayback()
  }, [sequenceStatus, startSequencePlayback, stopSingleAyahPlayback, toggleSequencePlayback])

  return (
    <div className="surah-detail-page">
      <Header />
      <main>
        <section className="surah-detail-workspace" aria-labelledby="surah-detail-title">
          <div className="container">
            <header className="surah-detail__header">
              <div className="surah-detail__actions">
                <Button as={Link} to="/quran" variant="outline" size="small">Back to Surahs</Button>
                <Button
                  aria-label={sequenceButtonLabel}
                  className="session-sequence-button"
                  disabled={!canPlaySurah}
                  onClick={toggleSurahSequence}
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
              </div>
              <div>
                <h1 id="surah-detail-title" dir="rtl" lang="ar">{visibleSurah.name}</h1>
              </div>
            </header>

            {error && (
              <div className="quran-state quran-state--error" role="alert">
                <p>{error}</p>
                {hasValidRank && <Button onClick={() => loadAyahPage(0, {replace: true})} variant="outline">Try again</Button>}
              </div>
            )}

            {!error && (
              <>
                {(audioError || sequenceError) && (
                  <p className="session-message" role="alert">{audioError || sequenceError}</p>
                )}

                <div className="session-ayah-list surah-ayah-list" aria-live="polite">
                  {ayahs.map((ayah) => (
                    <AyahCard
                      ayah={ayah}
                      isPlaying={playingAyahId === ayah.id}
                      key={ayah.id}
                      onPlay={playAyah}
                      surahName={visibleSurah.displayName}
                    />
                  ))}

                  {(isInitialLoading || isPageLoading) && <AyahSkeletonCards />}
                </div>

                {hasMoreAyahs && <div className="surah-detail__sentinel" ref={sentinelRef} aria-hidden="true" />}
              </>
            )}
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}

function AyahCard({ayah, isPlaying, onPlay, surahName}) {
  return (
    <button
      aria-label={`Play ayah ${ayah.rankInSurah} from ${surahName}`}
      className={`session-ayah-card surah-ayah-card${isPlaying ? ' is-playing' : ''}`}
      type="button"
      onClick={() => onPlay(ayah)}
    >
      <p dir="rtl" lang="ar">
        {ayah.content}
        <VerseMark value={ayah.rankInSurah} />
      </p>
      {isPlaying && <small>Playing</small>}
    </button>
  )
}

function AyahSkeletonCards() {
  return Array.from({length: SKELETON_CARD_COUNT}, (_, index) => (
    <div className="session-ayah-card surah-ayah-card surah-ayah-card--skeleton" aria-hidden="true" key={index}>
      <span />
      <span />
    </div>
  ))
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
      <span>{number}</span>
    </span>
  )
}

function normalizeSurah(rawSurah, fallbackRank) {
  const rank = Number(rawSurah?.rank ?? fallbackRank)

  return {
    id: rawSurah?.id,
    rank,
    displayName: rawSurah?.displayName ?? getSurahName(rank) ?? `Surah ${rank}`,
    name: rawSurah?.name ?? getSurahName(rank) ?? `Surah ${rank}`,
    ayahCount: Number(rawSurah?.ayahCount ?? SURAH_AYAH_COUNTS[rank - 1] ?? 0),
  }
}

function normalizeAyahs(rawAyahs = []) {
  return rawAyahs.map((ayah) => ({
    id: ayah.id,
    rankInSurah: Number(ayah.rankInSurah ?? ayah.ayahRankInSurah ?? ayah.rank),
    content: ayah.content ?? ayah.ayahContent ?? '',
    pageNumber: ayah.pageNumber,
  }))
}

function mergeAyahs(currentAyahs, nextAyahs) {
  const seen = new Set(currentAyahs.map((ayah) => ayah.id))
  const uniqueNextAyahs = nextAyahs.filter((ayah) => {
    if (seen.has(ayah.id)) {
      return false
    }

    seen.add(ayah.id)
    return true
  })

  return [...currentAyahs, ...uniqueNextAyahs]
}

async function resolveAudioReciter(audioReciterRef) {
  if (audioReciterRef.current) {
    return audioReciterRef.current
  }

  const reciters = await listReciters()
  const list = Array.isArray(reciters) ? reciters : reciters?.content ?? []
  const reciter = list.find((item) => item.name?.toLowerCase() === 'alafasy')
    ?? list.find((item) => item.name?.toLowerCase().includes('alafasy'))
    ?? list[0]

  if (!reciter?.id) {
    throw new Error('Audio is not available yet.')
  }

  audioReciterRef.current = reciter
  return reciter
}

function wait(duration) {
  return new Promise((resolve) => {
    window.setTimeout(resolve, duration)
  })
}

export default SurahDetailPage
