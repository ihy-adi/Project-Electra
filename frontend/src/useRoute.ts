import { useSyncExternalStore } from 'react'

function onHashChange(callback: () => void) {
  window.addEventListener('hashchange', callback)
  return () => window.removeEventListener('hashchange', callback)
}

/** The page address after the #, in pieces: "#projects/12/edit" gives ["projects", "12", "edit"]. */
export function useRoute(): string[] {
  const hash = useSyncExternalStore(onHashChange, () => window.location.hash)
  return hash.slice(1).split('/')
}

export function goTo(route: string) {
  window.location.hash = route
}
