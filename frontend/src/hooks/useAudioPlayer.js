import {useCallback, useEffect, useRef, useState} from 'react'

export const AUDIO_STATUS = Object.freeze({
  IDLE: 'idle',
  LOADING: 'loading',
  PLAYING: 'playing',
  PAUSED: 'paused',
  ERROR: 'error',
})

export function createAudioElement(url, {preload = 'auto'} = {}) {
  const audio = new Audio(url)
  audio.preload = preload
  return audio
}

export function releaseAudioElement(audio) {
  if (!audio) {
    return
  }

  audio.pause()
  audio.removeAttribute('src')
  audio.load()
}

function useAudioPlayer() {
  const audioRef = useRef(null)
  const requestIdRef = useRef(0)
  const [state, setState] = useState({
    activeKey: '',
    error: '',
    status: AUDIO_STATUS.IDLE,
  })

  const stopCurrentAudio = useCallback(() => {
    if (audioRef.current) {
      releaseAudioElement(audioRef.current)
      audioRef.current = null
    }
  }, [])

  const isCurrentRequest = useCallback((requestId) => (
    requestIdRef.current === requestId
  ), [])

  const beginRequest = useCallback(({key = '', status = AUDIO_STATUS.LOADING, clearError = true} = {}) => {
    const requestId = requestIdRef.current + 1
    requestIdRef.current = requestId
    stopCurrentAudio()
    setState((current) => ({
      activeKey: key,
      error: clearError ? '' : current.error,
      status,
    }))
    return requestId
  }, [stopCurrentAudio])

  const clearError = useCallback(() => {
    setState((current) => current.error ? {...current, error: ''} : current)
  }, [])

  const fail = useCallback((requestId, message) => {
    if (!isCurrentRequest(requestId)) {
      return false
    }

    stopCurrentAudio()
    setState({
      activeKey: '',
      error: message,
      status: AUDIO_STATUS.ERROR,
    })
    return true
  }, [isCurrentRequest, stopCurrentAudio])

  const stop = useCallback(({clearError: shouldClearError = false} = {}) => {
    requestIdRef.current += 1
    stopCurrentAudio()
    setState((current) => ({
      activeKey: '',
      error: shouldClearError ? '' : current.error,
      status: AUDIO_STATUS.IDLE,
    }))
  }, [stopCurrentAudio])

  const playUrl = useCallback(async ({
    errorMessage = 'Select play again if audio does not start.',
    key = '',
    onEnded,
    requestId,
    url,
  } = {}) => {
    const playbackRequestId = requestId ?? beginRequest({key})

    if (!url) {
      fail(playbackRequestId, errorMessage)
      return false
    }

    if (!isCurrentRequest(playbackRequestId)) {
      return false
    }

    stopCurrentAudio()

    const audio = createAudioElement(url)
    audioRef.current = audio
    setState({
      activeKey: key,
      error: '',
      status: AUDIO_STATUS.LOADING,
    })

    audio.addEventListener('ended', () => {
      if (!isCurrentRequest(playbackRequestId) || audioRef.current !== audio) {
        return
      }

      audioRef.current = null
      releaseAudioElement(audio)
      setState({
        activeKey: '',
        error: '',
        status: AUDIO_STATUS.IDLE,
      })
      onEnded?.()
    }, {once: true})

    audio.addEventListener('error', () => {
      if (isCurrentRequest(playbackRequestId) && audioRef.current === audio) {
        fail(playbackRequestId, errorMessage)
      }
    }, {once: true})

    try {
      await audio.play()
    } catch {
      fail(playbackRequestId, errorMessage)
      return false
    }

    if (!isCurrentRequest(playbackRequestId)) {
      releaseAudioElement(audio)

      if (audioRef.current === audio) {
        audioRef.current = null
      }

      return false
    }

    setState({
      activeKey: key,
      error: '',
      status: AUDIO_STATUS.PLAYING,
    })
    return true
  }, [beginRequest, fail, isCurrentRequest, stopCurrentAudio])

  useEffect(() => () => {
    requestIdRef.current += 1
    stopCurrentAudio()
  }, [stopCurrentAudio])

  return {
    activeKey: state.activeKey,
    beginRequest,
    clearError,
    error: state.error,
    fail,
    isCurrentRequest,
    playUrl,
    status: state.status,
    stop,
  }
}

export default useAudioPlayer
