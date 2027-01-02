import { useState, type ReactNode } from 'react'
import type { Part, PartLabel } from './api'
import { PartRow } from './PartRow'
import { usePartSearch } from './usePartSearch'

type Props = {
  /** How many of each part are chosen, by part id. */
  quantities: ReadonlyMap<number, { quantity: number }>
  onChange: (part: PartLabel, quantity: number) => void
  /** Shown under the results, for example a way to suggest a missing part. */
  after?: (typed: string) => ReactNode
}

/** A search box with results that can be ticked and counted. */
export function PartSearch({ quantities, onChange, after }: Props) {
  const [typed, setTyped] = useState('')
  const search = usePartSearch(typed)

  const rows = (parts: Part[]) =>
    parts.map((part) => (
      <PartRow key={part.id} part={part} quantity={quantities.get(part.id)?.quantity} onChange={onChange} />
    ))

  return (
    <>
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
          {search.status === 'failed' && 'The search is not working right now.'}
          {search.status === 'done' &&
            search.results.families.length + search.results.parts.length === 0 &&
            `Nothing found for “${typed.trim()}”.`}
        </p>
        {search.status === 'done' && (
          <>
            {search.results.families.map((family) => (
              <section key={family.id} className="family">
                <h2>
                  {family.name}: <span>which one?</span>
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
            {after?.(typed.trim())}
          </>
        )}
      </section>
    </>
  )
}
