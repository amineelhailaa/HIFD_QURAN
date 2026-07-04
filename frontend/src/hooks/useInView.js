import {useEffect, useRef, useState} from 'react'

function prefersReducedMotion() {
  return window.matchMedia('(prefers-reduced-motion: reduce)').matches
}

function useInView() {
  const ref = useRef(null)
  const [isVisible, setIsVisible] = useState(() => (
    typeof window !== 'undefined' && prefersReducedMotion()
  ))

  useEffect(() => {
    if (prefersReducedMotion()) {
      return undefined
    }

    const node = ref.current

    if (!node) {
      return undefined
    }

    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          setIsVisible(true)
          observer.unobserve(entry.target)
        }
      },
      {
        rootMargin: '0px 0px -14% 0px',
        threshold: 0.18,
      },
    )

    observer.observe(node)

    return () => observer.disconnect()
  }, [])

  return {ref, isVisible}
}

export default useInView
