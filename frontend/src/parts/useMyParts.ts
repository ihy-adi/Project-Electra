import { useEffect, useRef, useState } from 'react'
import { loadMyParts, saveMyPart, type PartLabel, type PartQuantity } from './api'

const byId = (parts: PartQuantity[]) => new Map(parts.map((entry) => [entry.part.id, entry]))

/** The user's saved parts. A change shows at once and is saved in the background. */
export function useMyParts() {
  const [parts, setParts] = useState<ReadonlyMap<number, PartQuantity>>(new Map())
  const [status, setStatus] = useState<'loading' | 'ready' | 'failed' | 'notSaved'>('loading')
  // One save at a time, in order: otherwise quick clicks could overtake each other.
  const saving = useRef(Promise.resolve())

  useEffect(() => {
    loadMyParts().then(
      (loaded) => {
        setParts(byId(loaded))
        setStatus('ready')
      },
      () => setStatus('failed'),
    )
  }, [])

  function setQuantity(part: PartLabel, quantity: number) {
    setStatus('ready')
    setParts((current) => {
      const next = new Map(current)
      if (quantity > 0) next.set(part.id, { part, quantity })
      else next.delete(part.id)
      return next
    })
    saving.current = saving.current.then(async () => {
      try {
        await saveMyPart(part.id, quantity)
      } catch {
        setStatus('notSaved')
        // Show what is really saved.
        await loadMyParts().then((loaded) => setParts(byId(loaded)), () => {})
      }
    })
  }

  return { parts, status, setQuantity }
}
