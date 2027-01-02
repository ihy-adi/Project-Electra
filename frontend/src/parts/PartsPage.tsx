import { PartRow } from './PartRow'
import { PartSearch } from './PartSearch'
import { SuggestPart } from './SuggestPart'
import { useMyParts } from './useMyParts'

export function PartsPage() {
  const { parts, status, setQuantity } = useMyParts()

  // Ticking before the saved parts are known would show wrong quantities.
  if (status === 'loading' || status === 'failed') {
    return (
      <main>
        <h1>What parts do you have?</h1>
        <p className="message" role="status">
          {status === 'loading' ? 'Loading…' : 'Your parts could not be loaded. Please try again later.'}
        </p>
      </main>
    )
  }

  const mine = [...parts.values()].sort((a, b) => a.part.name.localeCompare(b.part.name))
  return (
    <main>
      <h1>What parts do you have?</h1>
      <PartSearch
        quantities={parts}
        onChange={setQuantity}
        after={(typed) => <SuggestPart key={typed} typed={typed} />}
      />

      <section className="yours">
        <h2>Your parts ({mine.length})</h2>
        <p className="problem" role="alert">
          {status === 'notSaved' && 'Your last change could not be saved.'}
        </p>
        {mine.length > 0 ? (
          <ul>
            {mine.map(({ part, quantity }) => (
              <PartRow key={part.id} part={part} quantity={quantity} onChange={setQuantity} />
            ))}
          </ul>
        ) : (
          <p className="message">Nothing yet. Search for a part and tick it.</p>
        )}
      </section>
    </main>
  )
}
