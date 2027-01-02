import { getJson, sendJson } from '../http'

/** Enough to show a part in a list. */
export type PartLabel = { id: number; name: string; category?: string; description?: string }

export type Part = Required<PartLabel> & { familyId: number | null }

export type Family = { id: number; name: string; parts: Part[] }

export type SearchResults = { families: Family[]; parts: Part[] }

/** A part with how many: owned by the user, or used in a project. */
export type PartQuantity = { part: PartLabel; quantity: number }

type SearchResponse = { families: { id: number; name: string }[]; parts: Part[] }

/** Searches the catalogue and loads the choices of every matching family. */
export async function searchParts(text: string, signal: AbortSignal): Promise<SearchResults> {
  const found = await getJson<SearchResponse>(`/api/parts?q=${encodeURIComponent(text)}`, signal)

  // Keep families where a word starts with the text: "re" is about resistors, not "Jumper wires".
  const typed = text.toLowerCase()
  const relevant = found.families.filter((family) =>
    ` ${family.name.toLowerCase()}`.includes(` ${typed}`),
  )
  const families = await Promise.all(
    relevant.map((family) => getJson<Family>(`/api/part-families/${family.id}`, signal)),
  )

  // A part already offered under its family is not listed a second time.
  const familyIds = new Set(families.map((family) => family.id))
  const parts = found.parts.filter(
    (part) => part.familyId === null || !familyIds.has(part.familyId),
  )
  return { families, parts }
}

export const loadMyParts = () => getJson<PartQuantity[]>('/api/my/parts')

/** 0 removes the part. */
export const saveMyPart = (partId: number, quantity: number) =>
  quantity > 0
    ? sendJson('PUT', `/api/my/parts/${partId}`, { quantity })
    : sendJson('DELETE', `/api/my/parts/${partId}`)

export const suggestPart = (name: string, note: string) =>
  sendJson('POST', '/api/part-suggestions', { name, note })
