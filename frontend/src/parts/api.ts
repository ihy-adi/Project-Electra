export type Part = {
  id: number
  name: string
  category: string
  description: string
  familyId: number | null
}

export type Family = { id: number; name: string; parts: Part[] }

export type SearchResults = { families: Family[]; parts: Part[] }

type SearchResponse = { families: { id: number; name: string }[]; parts: Part[] }

async function getJson<T>(url: string, signal: AbortSignal): Promise<T> {
  const response = await fetch(url, { signal })
  if (!response.ok) {
    throw new Error(`${url} answered ${response.status}`)
  }
  return response.json()
}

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
