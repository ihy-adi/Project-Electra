import { useSyncExternalStore } from 'react'
import './App.css'
import { BuildPage } from './build/BuildPage'
import { PartsPage } from './parts/PartsPage'

const BUILD = '#build'

function onHashChange(callback: () => void) {
  window.addEventListener('hashchange', callback)
  return () => window.removeEventListener('hashchange', callback)
}

function App() {
  const hash = useSyncExternalStore(onHashChange, () => window.location.hash)
  const building = hash === BUILD

  return (
    <>
      <header>
        <span>Electra</span>
        <nav>
          <a href="#parts" aria-current={building ? undefined : 'page'}>
            Parts
          </a>
          <a href={BUILD} aria-current={building ? 'page' : undefined}>
            I want to build…
          </a>
        </nav>
      </header>
      {/* Both pages stay loaded, so ticked parts survive a visit to the other page. */}
      <div hidden={building}>
        <PartsPage />
      </div>
      <div hidden={!building}>
        <BuildPage />
      </div>
    </>
  )
}

export default App
