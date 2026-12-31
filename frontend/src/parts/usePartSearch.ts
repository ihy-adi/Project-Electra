import { useEffect, useState } from 'react'
import { searchParts, type SearchResults } from './api'

const MIN_LETTERS = 2
const WAIT_MS = 250

export type SearchState =
  | { status: 'idle' }
  | { status: 'loading' }
  | { status: 'failed' }
  | { status: 'done'; results: SearchResults }

/** Searches shortly after the last key press, and drops answers to text that has since changed. */
export function usePartSearch(typed: string): SearchState {
  const text = typed.trim()
  const [answer, setAnswer] = useState<{ text: string; results: SearchResults | null } | null>(null)

  useEffect(() => {
    if (text.length < MIN_LETTERS) {
      return
    }
    const controller = new AbortController()
    const timer = setTimeout(async () => {
      try {
        const results = await searchParts(text, controller.signal)
        setAnswer({ text, results })
      } catch {
        if (!controller.signal.aborted) {
          setAnswer({ text, results: null })
        }
      }
    }, WAIT_MS)

    return () => {
      clearTimeout(timer)
      controller.abort()
    }
  }, [text])

  if (text.length < MIN_LETTERS) {
    return { status: 'idle' }
  }
  if (answer?.text !== text) {
    return { status: 'loading' }
  }
  return answer.results ? { status: 'done', results: answer.results } : { status: 'failed' }
}
