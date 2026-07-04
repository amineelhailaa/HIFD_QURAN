import {useCallback, useEffect, useMemo, useRef, useState} from 'react'
import {Link, useParams} from 'react-router-dom'
import Footer from '../components/layout/Footer.jsx'
import Header from '../components/layout/Header.jsx'
import Button from '../components/ui/Button.jsx'
import {getReciterAyahAudio, getSurahDetails, listReciters} from '../lib/api.js'
import {getSurahName, SURAH_AYAH_COUNTS} from '../lib/quranReferences.js'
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
  const [audioError, setAudioError] = useState('')
  const [playingAyahId, setPlayingAyahId] = useState('')
  const audioRef = useRef(null)
  const audioReciterRef = useRef(null)
  const sentinelRef = useRef(null)
  const activeRankRef = useRef(rank)
  const pageLoadRef = useRef({loading: false, pages: new Set()})
  const playbackRequestRef = useRef(0)

  const hasMoreAyahs = pageInfo.totalPages === null || pageInfo.nextPage < pageInfo.totalPages

  const applySurahResponse = useCallback((response, pageNumber, replace) => {
    const ayahPage = response?.ayahs ?? {}
    const nextAyahs = normalizeAyahs(ayahPage.content)
    const currentPage = Number(ayahPage.page ?? pageNumber)

    setSurah(normalizeSurah(response?.surah, rank))
    setAyahs((currentAyahs) => replace ? nextAyahs : mergeAyahs(currentAyahs, nextAyahs))
    setPageInfo({
      nextPage: currentPage + 1,
      totalPages: Number(ayahPage.totalPages ?? currentPage + 1),
    })
    pageLoadRef.current.pages.add(pageNumber)
  }, [rank])

  const loadAyahPage = useCallback(async (pageNumber, {replace = false} = {}) => {
    if (!hasValidRank || pageLoadRef.current.loading || (!replace && pageLoadRef.current.pages.has(pageNumber))) {
      return
    }

    pageLoadRef.current.loading = true
    setError('')
    setAudioError('')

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
  }, [applySurahResponse, hasValidRank, rank])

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

  useEffect(() => {
    return () => {
      playbackRequestRef.current += 1

      if (audioRef.current) {
        audioRef.current.pause()
        audioRef.current = null
      }
    }
  }, [])

  const fallbackSurah = useMemo(() => normalizeSurah(null, rank), [rank])
  const visibleSurah = surah ?? fallbackSurah

  const playAyah = useCallback(async (ayah) => {
    if (!ayah?.id) {
      setAudioError('Audio is not available for this ayah.')
      return
    }

    const playbackRequestId = playbackRequestRef.current + 1
    playbackRequestRef.current = playbackRequestId

    if (audioRef.current) {
      audioRef.current.pause()
      audioRef.current = null
    }

    setAudioError('')
    setPlayingAyahId(ayah.id)

    try {
      const reciter = await resolveAudioReciter(audioReciterRef)

      if (playbackRequestRef.current !== playbackRequestId) {
        return
      }

      const audioResponse = await getReciterAyahAudio(reciter.id, ayah.id)

      if (playbackRequestRef.current !== playbackRequestId) {
        return
      }

      const audioUrl = audioResponse?.audioUrl
      if (!audioUrl) {
        throw new Error('Audio is not available for this ayah.')
      }

      const audio = new Audio(audioUrl)
      audioRef.current = audio
      audio.addEventListener('ended', () => {
        if (playbackRequestRef.current === playbackRequestId) {
          setPlayingAyahId('')
          audioRef.current = null
        }
      }, {once: true})
      await audio.play()

      if (playbackRequestRef.current !== playbackRequestId) {
        audio.pause()

        if (audioRef.current === audio) {
          audioRef.current = null
        }
      }
    } catch (requestError) {
      if (playbackRequestRef.current !== playbackRequestId) {
        return
      }

      setAudioError(requestError.message)
      setPlayingAyahId('')
    }
  }, [])

  return (
    <div className="surah-detail-page">
      <Header />
      <main>
        <section className="surah-detail-workspace" aria-labelledby="surah-detail-title">
          <div className="container">
            <header className="surah-detail__header">
              <Button as={Link} to="/quran" variant="outline" size="small">Back to Surahs</Button>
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
                {audioError && <p className="session-message" role="alert">{audioError}</p>}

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

export default SurahDetailPage
