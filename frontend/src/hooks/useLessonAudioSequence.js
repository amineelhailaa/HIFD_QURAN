import {useCallback, useMemo} from 'react'
import useAudioPlayer from './useAudioPlayer.js'
import useSequentialAudioPlayer from './useSequentialAudioPlayer.js'

function useLessonAudioSequence(ayahs = []) {
  const {
    beginRequest: beginSingleAudioRequest,
    error: singleAudioError,
    fail: failSingleAudioRequest,
    playUrl: playSingleAudioUrl,
    stop: stopSingleAudio,
  } = useAudioPlayer()
  const playableAyahCount = useMemo(() => {
    return ayahs.filter((ayah) => Boolean(ayah.audioUrl)).length
  }, [ayahs])

  const resolveSequenceAyah = useCallback((startIndex) => {
    const ayahIndex = findNextPlayableAyahIndex(ayahs, startIndex)

    if (ayahIndex === -1) {
      return null
    }

    return {
      index: ayahIndex,
      item: ayahs[ayahIndex],
    }
  }, [ayahs])

  const getSequenceKey = useCallback((ayah, ayahIndex) => {
    return ayah.id ?? `${ayah.surahName ?? 'ayah'}-${ayahIndex}`
  }, [])

  const resolveSequenceAudioUrl = useCallback((ayah) => ayah.audioUrl, [])

  const {
    error: sequenceError,
    start: startSequencePlayback,
    status: sequenceStatus,
    stop: stopSequencePlayback,
    toggle: toggleSequencePlayback,
  } = useSequentialAudioPlayer({
    autoplayBlockedMessage: 'Select play to start listening.',
    getKey: getSequenceKey,
    playBlockedMessage: 'Select play again if audio does not start.',
    resolveAudioUrl: resolveSequenceAudioUrl,
    resolveItem: resolveSequenceAyah,
    unavailableMessage: 'Audio is not available for this lesson part.',
  })

  const playAyah = useCallback(async (ayahIndex) => {
    stopSequencePlayback({clearError: true})
    const ayah = ayahs[ayahIndex]

    if (!ayah?.audioUrl) {
      const requestId = beginSingleAudioRequest()
      failSingleAudioRequest(requestId, 'Audio is not available for this ayah.')
      return
    }

    await playSingleAudioUrl({
      key: ayah.id ?? `${ayah.surahName ?? 'ayah'}-${ayahIndex}`,
      url: ayah.audioUrl,
    })
  }, [
    ayahs,
    beginSingleAudioRequest,
    failSingleAudioRequest,
    playSingleAudioUrl,
    stopSequencePlayback,
  ])

  const stopPlayback = useCallback((options) => {
    stopSequencePlayback(options)
    stopSingleAudio(options)
  }, [stopSequencePlayback, stopSingleAudio])

  return {
    canPlaySequence: playableAyahCount > 0,
    error: sequenceError || singleAudioError,
    playAyah,
    startSequencePlayback,
    status: sequenceStatus,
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
