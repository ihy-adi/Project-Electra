export type UsedProject = { id: number; title: string; description: string }

/** `partId` is null when the part is not in our catalogue. */
export type SuggestedPart = { partId: number | null; name: string; quantity: number }

export type BuildSuggestion = {
  found: boolean
  explanation: string
  projects: UsedProject[]
  parts: SuggestedPart[]
}

/** The backend runs, but AI is off in its settings. */
export class AiSwitchedOffError extends Error {}

export async function askWhatToBuild(wish: string): Promise<BuildSuggestion> {
  const response = await fetch('/api/ai/build-requests', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ wish }),
  })
  if (response.status === 503) {
    throw new AiSwitchedOffError()
  }
  if (!response.ok) {
    throw new Error(`The build request answered ${response.status}`)
  }
  return response.json()
}
