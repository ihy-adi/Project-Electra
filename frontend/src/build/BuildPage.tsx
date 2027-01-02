import { useState, type FormEvent } from 'react'
import { HttpError } from '../http'
import { askWhatToBuild, type BuildSuggestion } from './api'
import { Suggestion } from './Suggestion'

// The backend refuses anything shorter or longer.
const MIN_LETTERS = 3
const MAX_LETTERS = 500

type Answer =
  | { status: 'idle' }
  | { status: 'loading' }
  | { status: 'failed'; message: string }
  | { status: 'done'; suggestion: BuildSuggestion }

export function BuildPage() {
  const [wish, setWish] = useState('')
  const [answer, setAnswer] = useState<Answer>({ status: 'idle' })
  const loading = answer.status === 'loading'

  async function submit(event: FormEvent) {
    event.preventDefault()
    setAnswer({ status: 'loading' })
    try {
      setAnswer({ status: 'done', suggestion: await askWhatToBuild(wish.trim()) })
    } catch (error) {
      const message =
        error instanceof HttpError && error.status === 503
          ? 'AI suggestions are switched off.'
          : 'Suggestions are not working right now. Please try again later.'
      setAnswer({ status: 'failed', message })
    }
  }

  return (
    <main>
      <h1>What do you want to build?</h1>
      <form onSubmit={submit}>
        <label className="field">
          <span>Describe it in your own words</span>
          <textarea
            rows={3}
            placeholder="Something to stop my plants dying"
            maxLength={MAX_LETTERS}
            value={wish}
            onChange={(event) => setWish(event.target.value)}
          />
        </label>
        <button type="submit" className="primary" disabled={loading || wish.trim().length < MIN_LETTERS}>
          Suggest a project
        </button>
      </form>

      <section aria-label="Suggestion" aria-busy={loading}>
        <p className="message" role="status">
          {loading && 'Looking for a project that fits…'}
          {answer.status === 'failed' && answer.message}
          {answer.status === 'done' && !answer.suggestion.found && answer.suggestion.explanation}
        </p>
        {answer.status === 'done' && answer.suggestion.found && <Suggestion suggestion={answer.suggestion} />}
      </section>
    </main>
  )
}
