import {useEffect, useRef} from 'react'

function clamp(value, min, max) {
  return Math.min(Math.max(value, min), max)
}

function useHeroMotion() {
  const ref = useRef(null)

  useEffect(() => {
    const node = ref.current
    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)')
    const desktopPointer = window.matchMedia('(hover: hover) and (pointer: fine)')

    if (!node || reducedMotion.matches || !desktopPointer.matches) {
      return undefined
    }

    let frameId = null

    const update = () => {
      const rect = node.getBoundingClientRect()
      const progress = clamp(-rect.top / Math.max(rect.height * 0.82, 1), 0, 1)
      const lateProgress = clamp((progress - 0.58) / 0.42, 0, 1)

      node.style.setProperty('--hero-book-y', `${progress * 44}px`)
      node.style.setProperty('--hero-text-y', `${lateProgress * -24}px`)
      node.style.setProperty('--hero-text-scale', `${1 - lateProgress * 0.025}`)
      node.style.setProperty('--hero-text-opacity', `${1 - lateProgress * 0.68}`)

      frameId = null
    }

    const requestUpdate = () => {
      if (!frameId) {
        frameId = requestAnimationFrame(update)
      }
    }

    update()
    window.addEventListener('scroll', requestUpdate, {passive: true})
    window.addEventListener('resize', requestUpdate)

    return () => {
      window.removeEventListener('scroll', requestUpdate)
      window.removeEventListener('resize', requestUpdate)

      if (frameId) {
        cancelAnimationFrame(frameId)
      }
    }
  }, [])

  return ref
}

export default useHeroMotion
