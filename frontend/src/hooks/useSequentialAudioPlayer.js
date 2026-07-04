import {useCallback, useEffect, useRef, useState} from 'react'
import {AUDIO_STATUS, createAudioElement, releaseAudioElement} from './useAudioPlayer.js'

const COMPLETION_STATUS = Object.freeze({
  ABORTED: 'aborted',
  ENDED: 'ended',
  ERROR: 'error',
})

function useSequentialAudioPlayer({
  autoplayBlockedMessage = 'Select play to start listening.',
  getKey,
  playbackErrorMessage = 'Audio stopped unexpectedly. Select play to continue.',
  playBlockedMessage = 'Select play again if audio does not start.',
  resolveAudioUrl,
  resolveItem,
  unavailableMessage = 'Audio is not available for this lesson part.',
} = {}) {
  const audioRef = useRef(null)
  const abortRef = useRef(null)
  const requestRef = useRef(0)
  const playbackStateRef = useRef({index: 0, requestId: 0, status: AUDIO_STATUS.IDLE})
  const [state, setState] = useState({
    activeKey: '',
    error: '',
    status: AUDIO_STATUS.IDLE,
  })

  const releaseCurrentAudio = useCallback(() => {
    if (audioRef.current) {
      releaseAudioElement(audioRef.current)
      audioRef.current = null
    }
  }, [])

  const stop = useCallback(({clearError = false, updateState = true} = {}) => {
    const requestId = requestRef.current + 1
    requestRef.current = requestId
    abortRef.current?.abort()
    abortRef.current = null
    releaseCurrentAudio()
    playbackStateRef.current = {index: 0, requestId, status: AUDIO_STATUS.IDLE}

    if (updateState) {
      setState((current) => ({
        activeKey: '',
        error: clearError ? '' : current.error,
        status: AUDIO_STATUS.IDLE,
      }))
    }
  }, [releaseCurrentAudio])

  const start = useCallback(async ({autoplay = false, startIndex = 0} = {}) => {
    const requestId = requestRef.current + 1
    requestRef.current = requestId
    abortRef.current?.abort()

    const abortController = new AbortController()
    abortRef.current = abortController
    releaseCurrentAudio()
    setState({
      activeKey: '',
      error: '',
      status: AUDIO_STATUS.PLAYING,
    })

    try {
      let nextIndex = startIndex

      while (requestRef.current === requestId) {
        const resolved = await resolveItem?.(nextIndex)

        if (!resolved?.item) {
          break
        }

        const itemIndex = Number.isInteger(resolved.index) ? resolved.index : nextIndex
        const itemKey = getKey?.(resolved.item, itemIndex) ?? String(itemIndex)
        const audioUrl = await resolveAudioUrl?.(resolved.item, itemIndex)

        if (requestRef.current !== requestId) {
          return
        }

        if (!audioUrl) {
          throw new Error(unavailableMessage)
        }

        const audio = createAudioElement(audioUrl)
        audioRef.current = audio
        playbackStateRef.current = {index: itemIndex, requestId, status: AUDIO_STATUS.PLAYING}
        setState({
          activeKey: itemKey,
          error: '',
          status: AUDIO_STATUS.PLAYING,
        })

        const completion = waitForAudioCompletion(audio, abortController.signal)

        try {
          await audio.play()
        } catch {
          abortController.abort()
          throw new Error(autoplay ? autoplayBlockedMessage : playBlockedMessage)
        }

        const completionStatus = await completion

        if (completionStatus === COMPLETION_STATUS.ABORTED) {
          if (abortRef.current === abortController) {
            abortRef.current = null
          }

          return
        }

        if (requestRef.current !== requestId) {
          releaseAudioElement(audio)
          return
        }

        releaseAudioElement(audio)
        audioRef.current = null

        if (completionStatus === COMPLETION_STATUS.ERROR) {
          throw new Error(playbackErrorMessage)
        }

        nextIndex = itemIndex + 1
      }

      if (requestRef.current === requestId) {
        abortRef.current = null
        playbackStateRef.current = {index: 0, requestId, status: AUDIO_STATUS.IDLE}
        setState({
          activeKey: '',
          error: '',
          status: AUDIO_STATUS.IDLE,
        })
      }
    } catch (error) {
      if (requestRef.current === requestId) {
        releaseCurrentAudio()
        abortRef.current = null
        playbackStateRef.current = {index: 0, requestId, status: AUDIO_STATUS.IDLE}
        setState({
          activeKey: '',
          error: error.message,
          status: AUDIO_STATUS.IDLE,
        })
      }
    }
  }, [
    autoplayBlockedMessage,
    getKey,
    playbackErrorMessage,
    playBlockedMessage,
    releaseCurrentAudio,
    resolveAudioUrl,
    resolveItem,
    unavailableMessage,
  ])

  const pause = useCallback(() => {
    if (state.status !== AUDIO_STATUS.PLAYING) {
      return
    }

    audioRef.current?.pause()
    playbackStateRef.current = {
      ...playbackStateRef.current,
      status: AUDIO_STATUS.PAUSED,
    }
    setState((current) => ({
      ...current,
      status: AUDIO_STATUS.PAUSED,
    }))
  }, [state.status])

  const resume = useCallback(async () => {
    if (state.status !== AUDIO_STATUS.PAUSED) {
      return
    }

    const playbackState = playbackStateRef.current

    if (!audioRef.current) {
      void start({startIndex: playbackState.index})
      return
    }

    setState((current) => ({...current, error: ''}))

    try {
      await audioRef.current.play()

      if (requestRef.current === playbackState.requestId) {
        playbackStateRef.current = {
          ...playbackState,
          status: AUDIO_STATUS.PLAYING,
        }
        setState((current) => ({
          ...current,
          status: AUDIO_STATUS.PLAYING,
        }))
      }
    } catch {
      if (requestRef.current === playbackState.requestId) {
        setState((current) => ({
          ...current,
          error: playBlockedMessage,
        }))
      }
    }
  }, [playBlockedMessage, start, state.status])

  const toggle = useCallback(() => {
    if (state.status === AUDIO_STATUS.PLAYING) {
      pause()
      return
    }

    if (state.status === AUDIO_STATUS.PAUSED) {
      void resume()
      return
    }

    void start()
  }, [pause, resume, start, state.status])

  useEffect(() => () => {
    stop({updateState: false})
  }, [stop])

  return {
    activeKey: state.activeKey,
    error: state.error,
    pause,
    resume,
    start,
    status: state.status,
    stop,
    toggle,
  }
}

function waitForAudioCompletion(audio, signal) {
  return new Promise((resolve) => {
    const cleanup = () => {
      audio.removeEventListener('ended', handleEnded)
      audio.removeEventListener('error', handleError)
      signal.removeEventListener('abort', handleAbort)
    }
    const resolveOnce = (status) => {
      cleanup()
      resolve(status)
    }
    const handleEnded = () => resolveOnce(COMPLETION_STATUS.ENDED)
    const handleError = () => resolveOnce(COMPLETION_STATUS.ERROR)
    const handleAbort = () => resolveOnce(COMPLETION_STATUS.ABORTED)

    audio.addEventListener('ended', handleEnded, {once: true})
    audio.addEventListener('error', handleError, {once: true})
    signal.addEventListener('abort', handleAbort, {once: true})
  })
}

export default useSequentialAudioPlayer
