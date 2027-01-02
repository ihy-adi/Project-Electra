import { useCallback, useEffect, useState, type ReactNode } from 'react'
import './App.css'
import { SuggestionsPage } from './admin/SuggestionsPage'
import { logOut, whoAmI, type Me } from './auth/api'
import { LoginPage } from './auth/LoginPage'
import { BuildPage } from './build/BuildPage'
import { GlobePage } from './globe/GlobePage'
import { HttpError, LOGGED_OUT } from './http'
import { PartsPage } from './parts/PartsPage'
import { NextPage } from './projects/NextPage'
import { PortfolioPage } from './projects/PortfolioPage'
import { EditProjectPage, ProjectEditor } from './projects/ProjectEditor'
import { ProjectPage } from './projects/ProjectPage'
import { SharedPage } from './projects/SharedPage'
import { useRoute } from './useRoute'

const MENU = [
  ['parts', 'Parts'],
  ['projects', 'Projects'],
  ['next', 'What next?'],
  ['build', 'I want to build…'],
  ['globe', 'Globe'],
]

function projectPage(id: string | undefined, action: string | undefined): ReactNode {
  if (id === undefined) return <PortfolioPage />
  if (id === 'new') return <ProjectEditor />
  // The key starts the page afresh when another project is opened.
  return action === 'edit' ? <EditProjectPage key={id} id={Number(id)} /> : <ProjectPage key={id} id={Number(id)} />
}

function App() {
  const [page, second, third] = useRoute()
  return page === 'shared' ? (
    <>
      <header>
        <span>Electra</span>
      </header>
      <SharedPage key={second} token={second ?? ''} />
    </>
  ) : (
    <MemberPages page={page} id={second} action={third} />
  )
}

function MemberPages({ page, id, action }: { page: string; id?: string; action?: string }) {
  const [me, setMe] = useState<Me | 'loading' | 'loggedOut' | 'failed'>('loading')

  const loadMe = useCallback(() => {
    whoAmI().then(setMe, (error) =>
      setMe(error instanceof HttpError && error.status === 401 ? 'loggedOut' : 'failed'),
    )
  }, [])

  useEffect(() => {
    const onLoggedOut = () => setMe('loggedOut')
    window.addEventListener(LOGGED_OUT, onLoggedOut)
    loadMe()
    return () => window.removeEventListener(LOGGED_OUT, onLoggedOut)
  }, [loadMe])

  if (typeof me === 'string') {
    return (
      <>
        <header>
          <span>Electra</span>
        </header>
        {me === 'loggedOut' && <LoginPage onLogIn={loadMe} />}
        {me === 'failed' && (
          <main>
            <p className="message" role="status">
              Electra is not working right now. Check that the backend is running.
            </p>
          </main>
        )}
      </>
    )
  }

  const menu = me.admin ? [...MENU, ['suggestions', 'Suggestions']] : MENU
  const current = menu.some(([name]) => name === page) ? page : 'parts'
  return (
    <>
      <header>
        <span>Electra</span>
        <nav>
          {menu.map(([name, label]) => (
            <a key={name} href={`#${name}`} aria-current={name === current ? 'page' : undefined}>
              {label}
            </a>
          ))}
        </nav>
        <button type="button" className="link" onClick={() => logOut().then(() => setMe('loggedOut'), loadMe)}>
          Log out {me.displayName}
        </button>
      </header>
      {current === 'parts' && <PartsPage />}
      {current === 'projects' && projectPage(id, action)}
      {current === 'next' && <NextPage />}
      {current === 'build' && <BuildPage />}
      {current === 'globe' && <GlobePage />}
      {current === 'suggestions' && <SuggestionsPage />}
    </>
  )
}

export default App
