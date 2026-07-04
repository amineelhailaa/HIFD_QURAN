import {useEffect, useRef} from 'react'

function ScrollAtmosphere() {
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
      const shift = window.scrollY * -0.035
      node.style.setProperty('--grain-y', `${shift}px`)
      frameId = null
    }

    const requestUpdate = () => {
      if (!frameId) {
        frameId = requestAnimationFrame(update)
      }
    }

    update()
    window.addEventListener('scroll', requestUpdate, {passive: true})

    return () => {
      window.removeEventListener('scroll', requestUpdate)

      if (frameId) {
        cancelAnimationFrame(frameId)
      }
    }
  }, [])

  return <div className="scroll-atmosphere" ref={ref} aria-hidden="true" />
}

export default ScrollAtmosphere
