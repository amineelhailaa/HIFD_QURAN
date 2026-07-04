import {useCallback, useEffect, useMemo, useRef, useState} from 'react'
import {AUDIO_STATUS, createAudioElement, releaseAudioElement} from './useAudioPlayer.js'

const COMPLETION_STATUS = Object.freeze({
  ABORTED: 'aborted',
  ENDED: 'ended',
  ERROR: 'error',
})

function useLessonAudioSequence(ayahs = []) {
  const audioRef = useRef(null)
  const playbackRequestRef = useRef(0)
  const playbackAbortRef = useRef(null)
  const preloadedAudioRef = useRef(null)
  const playbackStateRef = useRef({index: 0, requestId: 0, status: AUDIO_STATUS.IDLE})
  const [error, setError] = useState('')
  const [status, setStatus] = useState(AUDIO_STATUS.IDLE)

  const playableAyahCount = useMemo(() => {
    return ayahs.filter((ayah) => Boolean(ayah.audioUrl)).length
  }, [ayahs])

  const releaseCurrentAudio = useCallback(() => {
    if (audioRef.current) {
      releaseAudioElement(audioRef.current)
      audioRef.current = null
    }
  }, [])

  const clearPreloadedAudio = useCallback(() => {
    if (preloadedAudioRef.current?.audio) {
      releaseAudioElement(preloadedAudioRef.current.audio)
      preloadedAudioRef.current = null
    }
  }, [])

  const stopPlayback = useCallback(({clearError = false, updateState = true} = {}) => {
    const requestId = playbackRequestRef.current + 1
    playbackRequestRef.current = requestId
    playbackAbortRef.current?.abort()
    playbackAbortRef.current = null
    releaseCurrentAudio()
    clearPreloadedAudio()
    playbackStateRef.current = {index: 0, requestId, status: AUDIO_STATUS.IDLE}

    if (updateState) {
      setStatus(AUDIO_STATUS.IDLE)

      if (clearError) {
        setError('')
      }
    }
  }, [clearPreloadedAudio, releaseCurrentAudio])

  const preloadNextAyah = useCallback((startIndex) => {
    clearPreloadedAudio()

    const nextIndex = findNextPlayableAyahIndex(ayahs, startIndex)

    if (nextIndex === -1) {
      return
    }

    const nextAyah = ayahs[nextIndex]
    const audio = createAudioElement(nextAyah.audioUrl)
    audio.load()
    preloadedAudioRef.current = {
      audio,
      audioUrl: nextAyah.audioUrl,
      index: nextIndex,
    }
  }, [ayahs, clearPreloadedAudio])

  const getAudioForAyah = useCallback((ayah, ayahIndex) => {
    const preloaded = preloadedAudioRef.current

    if (preloaded?.index === ayahIndex && preloaded.audioUrl === ayah.audioUrl) {
      preloadedAudioRef.current = null
      return preloaded.audio
    }

    return createAudioElement(ayah.audioUrl)
  }, [])

  const playAyah = useCallback(async (ayahIndex) => {
    const ayah = ayahs[ayahIndex]

    if (!ayah?.audioUrl) {
      setError('Audio is not available for this ayah.')
      return
    }

    const requestId = playbackRequestRef.current + 1
    playbackRequestRef.current = requestId
    playbackAbortRef.current?.abort()
    playbackAbortRef.current = null
    releaseCurrentAudio()
    clearPreloadedAudio()

    const audio = createAudioElement(ayah.audioUrl)
    audioRef.current = audio
    playbackStateRef.current = {index: ayahIndex, requestId, status: AUDIO_STATUS.IDLE}
    setStatus(AUDIO_STATUS.IDLE)
    setError('')

    audio.addEventListener('ended', () => {
      if (playbackRequestRef.current === requestId && audioRef.current === audio) {
        audioRef.current = null
        releaseAudioElement(audio)
      }
    }, {once: true})

    try {
      await audio.play()

      if (playbackRequestRef.current !== requestId) {
        releaseAudioElement(audio)

        if (audioRef.current === audio) {
          audioRef.current = null
        }
      }
    } catch {
      if (playbackRequestRef.current === requestId) {
        releaseAudioElement(audio)

        if (audioRef.current === audio) {
          audioRef.current = null
        }

        setError('Select play again if audio does not start.')
      }
    }
  }, [ayahs, clearPreloadedAudio, releaseCurrentAudio])

  const startSequencePlayback = useCallback(async ({autoplay = false, startIndex = 0} = {}) => {
    const firstPlayableIndex = findNextPlayableAyahIndex(ayahs, startIndex)

    if (firstPlayableIndex === -1) {
      setError('Audio is not available for this lesson part.')
      setStatus(AUDIO_STATUS.IDLE)
      return
    }

    const requestId = playbackRequestRef.current + 1
    playbackRequestRef.current = requestId
    playbackAbortRef.current?.abort()

    const abortController = new AbortController()
    playbackAbortRef.current = abortController
    releaseCurrentAudio()
    clearPreloadedAudio()
    setError('')
    setStatus(AUDIO_STATUS.PLAYING)

    let ayahIndex = firstPlayableIndex

    while (ayahIndex !== -1 && playbackRequestRef.current === requestId) {
      const ayah = ayahs[ayahIndex]
      const audio = getAudioForAyah(ayah, ayahIndex)
      audioRef.current = audio
      playbackStateRef.current = {index: ayahIndex, requestId, status: AUDIO_STATUS.PLAYING}
      preloadNextAyah(ayahIndex + 1)

      const completion = new Promise((resolve) => {
        const cleanup = () => {
          audio.removeEventListener('ended', handleEnded)
          audio.removeEventListener('error', handleError)
          abortController.signal.removeEventListener('abort', handleAbort)
        }
        const resolveOnce = (state) => {
          cleanup()
          resolve(state)
        }
        const handleEnded = () => resolveOnce(COMPLETION_STATUS.ENDED)
        const handleError = () => resolveOnce(COMPLETION_STATUS.ERROR)
        const handleAbort = () => resolveOnce(COMPLETION_STATUS.ABORTED)

        audio.addEventListener('ended', handleEnded, {once: true})
        audio.addEventListener('error', handleError, {once: true})
        abortController.signal.addEventListener('abort', handleAbort, {once: true})
      })

      try {
        await audio.play()
      } catch {
        abortController.abort()
        releaseAudioElement(audio)

        if (playbackRequestRef.current === requestId) {
          audioRef.current = null
          playbackStateRef.current = {index: ayahIndex, requestId, status: AUDIO_STATUS.IDLE}
          playbackAbortRef.current = null
          setStatus(AUDIO_STATUS.IDLE)
          setError(autoplay ? 'Select play to start listening.' : 'Select play again if audio does not start.')
        }

        return
      }

      const completionState = await completion

      if (completionState === COMPLETION_STATUS.ABORTED) {
        if (playbackAbortRef.current === abortController) {
          playbackAbortRef.current = null
        }

        return
      }

      if (playbackRequestRef.current !== requestId) {
        releaseAudioElement(audio)
        return
      }

      releaseAudioElement(audio)
      audioRef.current = null

      if (completionState === COMPLETION_STATUS.ERROR) {
        setError('Audio stopped unexpectedly. Select play to continue.')
        playbackStateRef.current = {index: ayahIndex, requestId, status: AUDIO_STATUS.IDLE}
        playbackAbortRef.current = null
        setStatus(AUDIO_STATUS.IDLE)
        return
      }

      ayahIndex = findNextPlayableAyahIndex(ayahs, ayahIndex + 1)
    }

    if (playbackRequestRef.current === requestId) {
      playbackAbortRef.current = null
      playbackStateRef.current = {index: 0, requestId, status: AUDIO_STATUS.IDLE}
      setStatus(AUDIO_STATUS.IDLE)
    }
  }, [ayahs, clearPreloadedAudio, getAudioForAyah, preloadNextAyah, releaseCurrentAudio])

  const pauseSequencePlayback = useCallback(() => {
    if (status !== AUDIO_STATUS.PLAYING) {
      return
    }

    audioRef.current?.pause()
    playbackStateRef.current = {
      ...playbackStateRef.current,
      status: AUDIO_STATUS.PAUSED,
    }
    setStatus(AUDIO_STATUS.PAUSED)
  }, [status])

  const resumeSequencePlayback = useCallback(async () => {
    if (status !== AUDIO_STATUS.PAUSED) {
      return
    }

    const playbackState = playbackStateRef.current

    if (!audioRef.current) {
      void startSequencePlayback({startIndex: playbackState.index})
      return
    }

    setError('')

    try {
      await audioRef.current.play()

      if (playbackRequestRef.current === playbackState.requestId) {
        playbackStateRef.current = {
          ...playbackState,
          status: AUDIO_STATUS.PLAYING,
        }
        setStatus(AUDIO_STATUS.PLAYING)
      }
    } catch {
      if (playbackRequestRef.current === playbackState.requestId) {
        setError('Select play again if audio does not start.')
      }
    }
  }, [startSequencePlayback, status])

  const toggleSequencePlayback = useCallback(() => {
    if (status === AUDIO_STATUS.PLAYING) {
      pauseSequencePlayback()
      return
    }

    if (status === AUDIO_STATUS.PAUSED) {
      resumeSequencePlayback()
      return
    }

    void startSequencePlayback()
  }, [pauseSequencePlayback, resumeSequencePlayback, startSequencePlayback, status])

  useEffect(() => () => {
    stopPlayback({updateState: false})
  }, [stopPlayback])

  return {
    canPlaySequence: playableAyahCount > 0,
    error,
    playAyah,
    startSequencePlayback,
    status,
    stopPlayback,
    toggleSequencePlayback,
  }
}

function findNextPlayableAyahIndex(ayahs, startIndex) {
  for (let index = startIndex; index < ayahs.length; index += 1) {
    if (ayahs[index]?.audioUrl) {
      return index
    }
  }

  return -1
}

export default useLessonAudioSequence
