import type { Loaded } from './useLoad'

/** What to show until there is data. */
export function LoadMessage({ state, notFound }: { state: Loaded<unknown>; notFound?: string }) {
  return (
    <p className="message" role="status">
      {state.status === 'loading' && 'Loading…'}
      {state.status === 'failed' &&
        (state.notFound && notFound ? notFound : 'This is not working right now. Please try again later.')}
    </p>
  )
}
