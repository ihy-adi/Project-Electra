import { useState, type FormEvent } from 'react'
import { explain, HttpError } from '../http'
import { logIn, register } from './api'

export function LoginPage({ onLogIn }: { onLogIn: () => void }) {
  const [joining, setJoining] = useState(false)
  const [busy, setBusy] = useState(false)
  const [problem, setProblem] = useState('')

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const field = (name: string) => String(form.get(name) ?? '')
    setBusy(true)
    setProblem('')
    try {
      if (joining) {
        await register({
          inviteCode: field('inviteCode'),
          displayName: field('displayName'),
          email: field('email'),
          password: field('password'),
        })
      }
      await logIn(field('email'), field('password'))
      onLogIn()
    } catch (error) {
      const wrong = error instanceof HttpError && error.status === 401
      setProblem(wrong ? 'That email and password do not match.' : explain(error, 'This is not working right now.'))
      setBusy(false)
    }
  }

  return (
    <main className="narrow">
      <h1>{joining ? 'Create your account' : 'Log in'}</h1>
      <form onSubmit={submit}>
        {joining && (
          <>
            <label className="field">
              <span>Invite code</span>
              <input name="inviteCode" required autoComplete="off" />
            </label>
            <label className="field">
              <span>Your name</span>
              <input name="displayName" required maxLength={50} autoComplete="nickname" />
            </label>
          </>
        )}
        <label className="field">
          <span>Email</span>
          <input name="email" type="email" required maxLength={254} autoComplete="username" />
        </label>
        <label className="field">
          <span>Password{joining && ' (at least 10 characters)'}</span>
          <input
            name="password"
            type="password"
            required
            minLength={joining ? 10 : undefined}
            maxLength={72}
            autoComplete={joining ? 'new-password' : 'current-password'}
          />
        </label>
        <p className="problem" role="alert">
          {problem}
        </p>
        <button type="submit" className="primary" disabled={busy}>
          {joining ? 'Create account' : 'Log in'}
        </button>
      </form>
      <button
        type="button"
        className="link"
        onClick={() => {
          setJoining(!joining)
          setProblem('')
        }}
      >
        {joining ? 'I already have an account' : 'I have an invite code'}
      </button>
    </main>
  )
}
