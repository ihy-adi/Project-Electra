/** The backend said no. `detail` is its explanation, when it gave one. */
export class HttpError extends Error {
  readonly status: number
  readonly detail: string | undefined

  constructor(status: number, detail?: string) {
    super(detail ?? `The server answered ${status}`)
    this.status = status
    this.detail = detail
  }
}

/** Sent to the window when the session has ended, so the app can show the login page. */
export const LOGGED_OUT = 'electra:logged-out'

/** Spring puts this token in a cookie. Sending it back in a header proves that our own page made the request. */
function csrfToken(): string {
  return document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/)?.[1] ?? ''
}

async function send(method: string, url: string, body?: BodyInit, type?: string, signal?: AbortSignal) {
  const headers = new Headers()
  if (method !== 'GET') {
    // Logging out removes the token. Any answer from the backend brings a new one.
    if (!csrfToken()) await fetch('/api/auth/me')
    headers.set('X-XSRF-TOKEN', csrfToken())
  }
  if (type) headers.set('Content-Type', type)

  const response = await fetch(url, { method, headers, body, signal })
  if (response.ok) return response
  if (response.status === 401) window.dispatchEvent(new Event(LOGGED_OUT))
  const problem = await response.json().catch(() => null)
  throw new HttpError(response.status, problem?.detail)
}

export async function getJson<T>(url: string, signal?: AbortSignal): Promise<T> {
  return (await send('GET', url, undefined, undefined, signal)).json()
}

/** Sends JSON. Use `T` only for calls that answer with something. */
export async function sendJson<T = void>(method: 'POST' | 'PUT' | 'DELETE', url: string, body?: unknown): Promise<T> {
  const response = await send(
    method,
    url,
    body === undefined ? undefined : JSON.stringify(body),
    body === undefined ? undefined : 'application/json',
  )
  const text = await response.text()
  return text ? JSON.parse(text) : (undefined as T)
}

/** Sends a form. The browser sets the content type itself. */
export async function sendForm(url: string, form: FormData | URLSearchParams): Promise<void> {
  await send('POST', url, form)
}

/** The backend's explanation when it gave one, otherwise the given text. */
export function explain(error: unknown, otherwise: string): string {
  return (error instanceof HttpError && error.status < 500 && error.detail) || otherwise
}
