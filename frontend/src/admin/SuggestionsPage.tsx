import { useState, type FormEvent } from 'react'
import { explain, sendJson } from '../http'
import { LoadMessage } from '../LoadMessage'
import { PartSearch } from '../parts/PartSearch'
import { useLoad } from '../useLoad'

type Suggestion = { id: number; name: string; note: string; suggestedBy: string }

type Waiting = {
  suggestions: Suggestion[]
  categories: string[]
  families: { id: number; name: string }[]
}

const NONE: ReadonlyMap<number, { quantity: number }> = new Map()

type CardProps = { suggestion: Suggestion; waiting: Waiting; onDecided: () => void }

function SuggestionCard({ suggestion, waiting, onDecided }: CardProps) {
  const [choice, setChoice] = useState<'approve' | 'link' | null>(null)
  const [problem, setProblem] = useState('')

  async function decide(decision: 'approve' | 'link' | 'reject', body?: unknown) {
    setProblem('')
    try {
      await sendJson('POST', `/api/admin/part-suggestions/${suggestion.id}/${decision}`, body)
      onDecided()
    } catch (error) {
      setProblem(explain(error, 'That did not work. Please try again.'))
    }
  }

  function approve(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    decide('approve', {
      name: form.get('name'),
      category: form.get('category'),
      description: form.get('description'),
      familyId: form.get('familyId') ? Number(form.get('familyId')) : null,
    })
  }

  return (
    <section className="card">
      <span className="part-name">{suggestion.name}</span>
      <span className="part-note">
        {suggestion.note && `${suggestion.note} · `}From {suggestion.suggestedBy}
      </span>
      <div className="actions">
        <button type="button" className="secondary" onClick={() => setChoice('approve')}>
          Add as a new part
        </button>
        <button type="button" className="secondary" onClick={() => setChoice('link')}>
          We have it already
        </button>
        <button type="button" className="secondary" onClick={() => decide('reject')}>
          Reject
        </button>
      </div>
      {choice === 'approve' && (
        <form onSubmit={approve}>
          <label className="field">
            <span>Name</span>
            <input name="name" required maxLength={100} defaultValue={suggestion.name} />
          </label>
          <label className="field">
            <span>Category</span>
            <select name="category" required defaultValue="">
              <option value="" disabled>
                Choose one
              </option>
              {waiting.categories.map((category) => (
                <option key={category}>{category}</option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>Family (optional)</span>
            <select name="familyId" defaultValue="">
              <option value="">None</option>
              {waiting.families.map((family) => (
                <option key={family.id} value={family.id}>
                  {family.name}
                </option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>Short description</span>
            <input name="description" maxLength={200} />
          </label>
          <button type="submit" className="primary">
            Add to the catalogue
          </button>
        </form>
      )}
      {choice === 'link' && (
        <>
          <p className="message">Tick the part it really is. People can then find it by both names.</p>
          <PartSearch quantities={NONE} onChange={(part) => decide('link', { partId: part.id })} />
        </>
      )}
      <p className="problem" role="alert">
        {problem}
      </p>
    </section>
  )
}

export function SuggestionsPage() {
  const [waiting, reload] = useLoad<Waiting>('/api/admin/part-suggestions')
  return (
    <main>
      <h1>Suggested parts</h1>
      {waiting.status !== 'done' ? (
        <LoadMessage state={waiting} />
      ) : waiting.data.suggestions.length === 0 ? (
        <p className="message">Nothing is waiting.</p>
      ) : (
        <div className="stack">
          {waiting.data.suggestions.map((suggestion) => (
            <SuggestionCard
              key={suggestion.id}
              suggestion={suggestion}
              waiting={waiting.data}
              onDecided={reload}
            />
          ))}
        </div>
      )}
    </main>
  )
}
