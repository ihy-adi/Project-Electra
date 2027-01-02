import { useState, type FormEvent } from 'react'
import { explain } from '../http'
import { suggestPart } from './api'

/** For a part that the catalogue does not have. An admin decides whether it is added. */
export function SuggestPart({ typed }: { typed: string }) {
  const [open, setOpen] = useState(false)
  const [message, setMessage] = useState('')

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    try {
      await suggestPart(String(form.get('name')), String(form.get('note')))
      setOpen(false)
      setMessage('Thanks! It will show up in the search once an admin has approved it.')
    } catch (error) {
      setMessage(explain(error, 'Your suggestion could not be sent. Please try again later.'))
    }
  }

  return (
    <div className="suggest">
      {open ? (
        <form onSubmit={submit}>
          <label className="field">
            <span>Name of the part</span>
            <input name="name" required maxLength={100} defaultValue={typed} />
          </label>
          <label className="field">
            <span>What is it? (optional)</span>
            <input name="note" maxLength={500} />
          </label>
          <button type="submit" className="primary">
            Send suggestion
          </button>
        </form>
      ) : (
        <button
          type="button"
          className="link"
          onClick={() => {
            setOpen(true)
            setMessage('')
          }}
        >
          Can’t find your part? Suggest it
        </button>
      )}
      <p className="message" role="status">
        {message}
      </p>
    </div>
  )
}
