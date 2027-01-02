import { useState } from 'react'
import { createShareLink, switchOffShareLink } from './api'

type Props = { projectId: number; token: string | null; onChange: () => void }

export function ShareLink({ projectId, token, onChange }: Props) {
  const [message, setMessage] = useState('')
  const link = `${window.location.origin}${window.location.pathname}#shared/${token}`

  async function change(action: () => Promise<unknown>) {
    setMessage('')
    try {
      await action()
      onChange()
    } catch {
      setMessage('That did not work. Please try again.')
    }
  }

  async function copy() {
    try {
      await navigator.clipboard.writeText(link)
      setMessage('Copied.')
    } catch {
      setMessage('Could not copy. Select the link and copy it yourself.')
    }
  }

  return (
    <section>
      <h2>Share</h2>
      {token === null ? (
        <>
          <p className="message">Only you can see this project.</p>
          <button type="button" className="secondary" onClick={() => change(() => createShareLink(projectId))}>
            Create a link
          </button>
        </>
      ) : (
        <>
          <p className="message">
            Anyone who gets this link can see this project and pass the link on. Your other projects stay private.
          </p>
          <div className="share">
            <input readOnly aria-label="Share link" value={link} onFocus={(event) => event.target.select()} />
            <button type="button" className="secondary" onClick={copy}>
              Copy
            </button>
            <button type="button" className="secondary" onClick={() => change(() => switchOffShareLink(projectId))}>
              Switch off
            </button>
          </div>
        </>
      )}
      <p className="message" role="status">
        {message}
      </p>
    </section>
  )
}
