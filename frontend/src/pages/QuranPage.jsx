import {useCallback, useEffect, useMemo, useState} from 'react'
import {Link} from 'react-router-dom'
import Footer from '../components/layout/Footer.jsx'
import Header from '../components/layout/Header.jsx'
import Button from '../components/ui/Button.jsx'
import LoadingSpinner from '../components/ui/LoadingSpinner.jsx'
import {listSurahs} from '../lib/api.js'
import {getSurahName, SURAH_AYAH_COUNTS} from '../lib/quranReferences.js'

const SURAH_PAGE_SIZE = 114

function QuranPage() {
  const [surahs, setSurahs] = useState([])
  const [sortOrder, setSortOrder] = useState('asc')
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  const loadSurahs = useCallback(async () => {
    setIsLoading(true)
    setError('')

    try {
      const response = await listSurahs({size: SURAH_PAGE_SIZE})
      setSurahs(normalizeSurahResponse(response))
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    let isMounted = true

    async function load() {
      setIsLoading(true)
      setError('')

      try {
        const response = await listSurahs({size: SURAH_PAGE_SIZE})

        if (isMounted) {
          setSurahs(normalizeSurahResponse(response))
        }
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

    load()

    return () => {
      isMounted = false
    }
  }, [])

  const sortedSurahs = useMemo(() => {
    return [...surahs].sort((first, second) => {
      return sortOrder === 'desc'
        ? second.rank - first.rank
        : first.rank - second.rank
    })
  }, [sortOrder, surahs])

  return (
    <div className="quran-page">
      <Header />
      <main>
        <section className="quran-workspace" aria-labelledby="quran-page-title">
          <div className="container">
            <header className="quran-page__header">
              <div>
                <span className="active-plan__eyebrow">Quran</span>
                <h1 id="quran-page-title">Browse Surahs</h1>
                <p>Move through the complete Surah list with clear names, ranks, and ayah counts.</p>
              </div>

              <label className="quran-sort">
                <span>Sort</span>
                <select
                  aria-label="Sort Surahs"
                  value={sortOrder}
                  onChange={(event) => setSortOrder(event.target.value)}
                >
                  <option value="asc">Surah 1-114</option>
                  <option value="desc">Surah 114-1</option>
                </select>
              </label>
            </header>

            {isLoading && (
              <div className="quran-state">
                <LoadingSpinner label="Loading Surahs" />
              </div>
            )}

            {!isLoading && error && (
              <div className="quran-state quran-state--error" role="alert">
                <p>{error}</p>
                <Button onClick={loadSurahs} variant="outline">Try again</Button>
              </div>
            )}

            {!isLoading && !error && sortedSurahs.length === 0 && (
              <div className="quran-state">
                <p>No Surahs are available yet.</p>
              </div>
            )}

            {!isLoading && !error && sortedSurahs.length > 0 && (
              <ol className="surah-grid" aria-label="Surah list">
                {sortedSurahs.map((surah) => (
                  <li key={surah.id ?? surah.rank}>
                    <SurahCard surah={surah} />
                  </li>
                ))}
              </ol>
            )}
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}

function SurahCard({surah}) {
  const titleId = `surah-${surah.rank}-title`

  return (
    <Link className="surah-card" to={`/quran/surahs/${surah.rank}`} aria-labelledby={titleId}>
      <div className="surah-card__number" aria-label={`Surah ${surah.rank}`}>
        <span>{surah.rank}</span>
      </div>
      <div className="surah-card__content">
        <div className="surah-card__names">
          <h2 id={titleId} dir="rtl" lang="ar">{surah.name}</h2>
          <p>{surah.displayName}</p>
        </div>
        <span className="surah-card__meta">{formatAyahCount(surah.ayahCount)}</span>
      </div>
    </Link>
  )
}

function normalizeSurahResponse(response) {
  const content = Array.isArray(response) ? response : response?.content ?? []

  return content
    .map(normalizeSurah)
    .filter((surah) => Number.isInteger(surah.rank) && surah.rank >= 1 && surah.rank <= 114)
}

function normalizeSurah(rawSurah) {
  const rank = Number(rawSurah?.rank ?? rawSurah?.surahRank ?? rawSurah?.number)
  const displayName = rawSurah?.displayName ?? getSurahName(rank) ?? `Surah ${rank}`
  const ayahCount = Number(
    rawSurah?.ayahCount
      ?? rawSurah?.surahAyahCount
      ?? SURAH_AYAH_COUNTS[rank - 1]
      ?? 0,
  )

  return {
    id: rawSurah?.id,
    rank,
    displayName,
    name: rawSurah?.name ?? displayName,
    ayahCount,
  }
}

function formatAyahCount(ayahCount) {
  return `${ayahCount} آية`
}

export default QuranPage
