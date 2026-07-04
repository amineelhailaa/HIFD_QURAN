import {useEffect, useRef, useState} from 'react'

const INTERACTIVE_SELECTOR = [
  'a',
  'button',
  'input',
  'textarea',
  'select',
  'summary',
  'label',
  '[contenteditable=""]',
  '[contenteditable="true"]',
  '[role="button"]',
  '[role="link"]',
  '[tabindex]:not([tabindex="-1"])',
].join(',')

const MAX_PARTICLES = 30
const PARTICLE_LIFETIME = 1120
const SPAWN_DISTANCE = 12

function canRunCursorEffect() {
  if (typeof window === 'undefined') {
    return false
  }

  const hasFinePointer = window.matchMedia('(hover: hover) and (pointer: fine)').matches
  const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches

  return hasFinePointer && !prefersReducedMotion
}

function isInteractiveTarget(target) {
  return target instanceof Element && Boolean(target.closest(INTERACTIVE_SELECTOR))
}

function createParticle(x, y, isInteractive, sequence) {
  const lane = sequence % 3 - 1
  const warmth = Math.random()
  const breeze = 0.12 + Math.random() * 0.16

  return {
    id: `${performance.now()}-${Math.random()}`,
    bornAt: performance.now(),
    x: x + lane * 1.8 + (Math.random() - 0.5) * 1.8,
    y: y + (Math.random() - 0.5) * 2.4,
    driftX: lane * 0.08 + breeze,
    driftY: -0.18 - Math.random() * 0.18,
    size: 2 + Math.random() * 3,
    color: warmth > 0.7 ? 'orange' : warmth > 0.38 ? 'amber' : 'gold',
    isInteractive,
  }
}

function RamadanCursor() {
  const frameRef = useRef(null)
  const particlesRef = useRef([])
  const pointerRef = useRef({x: 0, y: 0, hasMoved: false, isInteractive: false})
  const trailRef = useRef({x: 0, y: 0, initialized: false})
  const lastSpawnRef = useRef({x: 0, y: 0, time: 0})
  const sequenceRef = useRef(0)
  const [enabled, setEnabled] = useState(false)
  const [particles, setParticles] = useState([])

  useEffect(() => {
    const pointerQuery = window.matchMedia('(hover: hover) and (pointer: fine)')
    const motionQuery = window.matchMedia('(prefers-reduced-motion: reduce)')
    const updateEnabled = () => {
      const shouldEnable = canRunCursorEffect()

      if (!shouldEnable) {
        particlesRef.current = []
        setParticles([])
      }

      setEnabled(shouldEnable)
    }

    updateEnabled()
    pointerQuery.addEventListener('change', updateEnabled)
    motionQuery.addEventListener('change', updateEnabled)

    return () => {
      pointerQuery.removeEventListener('change', updateEnabled)
      motionQuery.removeEventListener('change', updateEnabled)
    }
  }, [])

  useEffect(() => {
    if (!enabled) {
      return undefined
    }

    const spawnParticle = (x, y, isInteractive) => {
      const nextParticles = [...particlesRef.current]
      const count = isInteractive ? 1 : 2

      for (let index = 0; index < count; index += 1) {
        sequenceRef.current += 1
        nextParticles.push(createParticle(x, y, isInteractive, sequenceRef.current))
      }

      particlesRef.current = nextParticles.slice(-MAX_PARTICLES)
    }

    const handlePointerMove = (event) => {
      if (event.pointerType && event.pointerType !== 'mouse') {
        return
      }

      const pointer = pointerRef.current
      const isInteractive = isInteractiveTarget(event.target)

      pointer.x = event.clientX
      pointer.y = event.clientY
      pointer.hasMoved = true
      pointer.isInteractive = isInteractive
    }

    const handlePointerLeave = () => {
      pointerRef.current.hasMoved = false
      trailRef.current.initialized = false
      particlesRef.current = []
      setParticles([])
    }

    const animate = () => {
      const now = performance.now()
      const pointer = pointerRef.current
      const trail = trailRef.current

      if (pointer.hasMoved) {
        if (!trail.initialized) {
          trail.x = pointer.x
          trail.y = pointer.y
          trail.initialized = true
          lastSpawnRef.current = {x: trail.x, y: trail.y, time: now}
        }

        trail.x += (pointer.x - trail.x) * 0.18
        trail.y += (pointer.y - trail.y) * 0.18

        const lastSpawn = lastSpawnRef.current
        const distance = Math.hypot(trail.x - lastSpawn.x, trail.y - lastSpawn.y)
        const delay = pointer.isInteractive ? 160 : 78

        if (distance >= SPAWN_DISTANCE && now - lastSpawn.time >= delay) {
          spawnParticle(trail.x, trail.y, pointer.isInteractive)
          lastSpawnRef.current = {x: trail.x, y: trail.y, time: now}
        }
      }

      particlesRef.current = particlesRef.current
        .map((particle) => {
          const age = now - particle.bornAt
          const progress = Math.min(age / PARTICLE_LIFETIME, 1)
          const easeOut = 1 - (1 - progress) ** 3
          const fade = (1 - progress) ** 2

          return {
            ...particle,
            age,
            opacity: Math.max(0, fade * (particle.isInteractive ? 0.34 : 0.72)),
            glow: Math.max(0, fade * (0.42 + Math.sin(progress * Math.PI) * 0.28)),
            scale: 0.88 + Math.sin(progress * Math.PI) * 0.16,
            renderX: particle.x + particle.driftX * easeOut * 26,
            renderY: particle.y + particle.driftY * easeOut * 32,
          }
        })
        .filter((particle) => particle.age < PARTICLE_LIFETIME)

      setParticles(particlesRef.current)
      frameRef.current = requestAnimationFrame(animate)
    }

    window.addEventListener('pointermove', handlePointerMove, {passive: true})
    document.addEventListener('pointerleave', handlePointerLeave)
    frameRef.current = requestAnimationFrame(animate)

    return () => {
      window.removeEventListener('pointermove', handlePointerMove)
      document.removeEventListener('pointerleave', handlePointerLeave)

      if (frameRef.current) {
        cancelAnimationFrame(frameRef.current)
      }

      particlesRef.current = []
      setParticles([])
    }
  }, [enabled])

  if (!enabled) {
    return null
  }

  return (
    <div className="ramadan-cursor" aria-hidden="true">
      {particles.map((particle) => (
        <span
          className={`ramadan-cursor__ember ramadan-cursor__ember--${particle.color}`}
          key={particle.id}
          style={{
            '--ember-x': `${particle.renderX ?? particle.x}px`,
            '--ember-y': `${particle.renderY ?? particle.y}px`,
            '--ember-size': `${particle.size}px`,
            '--ember-opacity': particle.opacity ?? 1,
            '--ember-scale': particle.scale ?? 0.6,
          }}
        >
          ✦
        </span>
      ))}
    </div>
  )
}

export default RamadanCursor
