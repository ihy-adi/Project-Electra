import { sendJson } from '../http'

export type UsedProject = { id: number; title: string; description: string }

/** `partId` is null when the part is not in our catalogue. `owned` is how many the user has. */
export type SuggestedPart = { partId: number | null; name: string; quantity: number; owned: number }

export type BuildSuggestion = {
  found: boolean
  explanation: string
  projects: UsedProject[]
  parts: SuggestedPart[]
}

export const askWhatToBuild = (wish: string) =>
  sendJson<BuildSuggestion>('POST', '/api/ai/build-requests', { wish })
