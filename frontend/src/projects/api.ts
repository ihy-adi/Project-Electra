import { getJson, sendForm, sendJson } from '../http'

export type NeededPart = { partId: number; name: string; quantity: number }

export type ProjectSummary = {
  id: number
  title: string
  description: string
  shared: boolean
  coverPhotoId: number | null
}

/** What both the owner and someone with the link can see. */
export type SharedProject = {
  title: string
  description: string
  parts: NeededPart[]
  photoIds: number[]
}

export type Project = SharedProject & { id: number; shareToken: string | null }

export type ProjectDetails = {
  title: string
  description: string
  parts: { partId: number; quantity: number }[]
}

export type BuildableProject = {
  id: number
  title: string
  description: string
  mine: boolean
  missing: { partId: number; name: string; needed: number; owned: number }[]
}

const project = (id: number) => `/api/my/projects/${id}`

export const loadProject = (id: number) => getJson<Project>(project(id))

/** Creates a project, or changes the one with the given id. Returns its id. */
export async function saveProject(id: number | null, details: ProjectDetails): Promise<number> {
  if (id === null) {
    return (await sendJson<{ id: number }>('POST', '/api/my/projects', details)).id
  }
  await sendJson('PUT', project(id), details)
  return id
}

export const deleteProject = (id: number) => sendJson('DELETE', project(id))

export const createShareLink = (id: number) => sendJson<{ token: string }>('POST', `${project(id)}/share-link`)

export const switchOffShareLink = (id: number) => sendJson('DELETE', `${project(id)}/share-link`)

export function addPhoto(id: number, photo: File) {
  const form = new FormData()
  form.append('photo', photo)
  return sendForm(`${project(id)}/photos`, form)
}

export const deletePhoto = (id: number, photoId: number) =>
  sendJson('DELETE', `${project(id)}/photos/${photoId}`)
