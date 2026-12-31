import { useState } from 'react'
import type { Part } from './api'
import { PartRow } from './PartRow'
import { usePartSearch } from './usePartSearch'

type OwnedPart = { part: Part; quantity: number }

export function PartsPage() {
  const [typed, setTyped] = useState('')
  // Kept only while the page is open. Saving comes with accounts.
  const [owned, setOwned] = useState<ReadonlyMap<number, OwnedPart>>(new Map())
  const search = usePartSearch(typed)

  function setQuantity(part: Part, quantity: number) {
    setOwned((current) => {
      const next = new Map(current)
      if (quantity > 0) {
        next.set(part.id, { part, quantity })
      } else {
        next.delete(part.id)
      }
      return next
    })
  }

  function rows(parts: Part[]) {
    return parts.map((part) => (
      <PartRow key={part.id} part={part} quantity={owned.get(part.id)?.quantity} onChange={setQuantity} />
    ))
  }

  return (
    <main>
      <h1>What parts do you have?</h1>
      <label className="search">
        <span>Search for a part</span>
        <input
          type="search"
          placeholder="LED, ESP32, servo…"
          autoComplete="off"
          spellCheck={false}
          maxLength={100}
          value={typed}
          onChange={(event) => setTyped(event.target.value)}
        />
      </label>

      <section aria-label="Search results" aria-busy={search.status === 'loading'}>
        <p className="message" role="status">
          {search.status === 'idle' && 'Type at least two letters.'}
          {search.status === 'loading' && 'Searching…'}
          {search.status === 'failed' && 'The search is not working right now. Check that the backend is running.'}
          {search.status === 'done' &&
            search.results.families.length + search.results.parts.length === 0 &&
            `Nothing found for “${typed.trim()}”.`}
        </p>
        {search.status === 'done' && (
          <>
            {search.results.families.map((family) => (
              <section key={family.id} className="family">
                <h2>
                  {family.name}: <span>which one do you have?</span>
                </h2>
                <ul>{rows(family.parts)}</ul>
              </section>
            ))}
            {search.results.parts.length > 0 && (
              <section>
                {search.results.families.length > 0 && <h2>Other parts</h2>}
                <ul>{rows(search.results.parts)}</ul>
              </section>
            )}
          </>
        )}
      </section>

      {owned.size > 0 && (
        <section className="yours">
          <h2>Your parts ({owned.size})</h2>
          <ul>{rows([...owned.values()].map((entry) => entry.part))}</ul>
          <p className="message">This list is not saved yet. It clears when you close or reload the page.</p>
        </section>
      )}
    </main>
  )
}
