import { useCallback, useEffect, useState } from 'react'
import { getJson, HttpError } from './http'

export type Loaded<T> =
  | { status: 'loading' }
  | { status: 'failed'; notFound: boolean }
  | { status: 'done'; data: T }

/** Loads something when the page opens. `reload` loads it again and keeps showing the old data meanwhile. */
export function useLoad<T>(url: string): [Loaded<T>, () => void] {
  const [state, setState] = useState<Loaded<T>>({ status: 'loading' })
  const [round, setRound] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    getJson<T>(url, controller.signal).then(
      (data) => setState({ status: 'done', data }),
      (error) => {
        if (!controller.signal.aborted) {
          setState({ status: 'failed', notFound: error instanceof HttpError && error.status === 404 })
        }
      },
    )
    return () => controller.abort()
  }, [url, round])

  return [state, useCallback(() => setRound((current) => current + 1), [])]
}
