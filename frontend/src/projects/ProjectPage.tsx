import { useState, type ChangeEvent } from 'react'
import { explain } from '../http'
import { LoadMessage } from '../LoadMessage'
import { useLoad } from '../useLoad'
import { goTo } from '../useRoute'
import { addPhoto, deletePhoto, deleteProject, type Project } from './api'
import { ProjectView } from './ProjectView'
import { ShareLink } from './ShareLink'

export function ProjectPage({ id }: { id: number }) {
  const url = `/api/my/projects/${id}`
  const [project, reload] = useLoad<Project>(url)
  const [uploading, setUploading] = useState(false)
  const [problem, setProblem] = useState('')

  if (project.status !== 'done') {
    return (
      <main>
        <LoadMessage state={project} notFound="There is no such project." />
      </main>
    )
  }

  async function attempt(action: () => Promise<unknown>, otherwise: string) {
    setProblem('')
    try {
      await action()
    } catch (error) {
      setProblem(explain(error, otherwise))
    }
  }

  async function upload(event: ChangeEvent<HTMLInputElement>) {
    const input = event.target
    const files = [...(input.files ?? [])]
    setUploading(true)
    await attempt(async () => {
      for (const file of files) {
        await addPhoto(id, file)
      }
    }, 'The photo could not be added.')
    input.value = ''
    setUploading(false)
    reload()
  }

  function remove() {
    if (window.confirm('Delete this project and its photos? This cannot be undone.')) {
      attempt(async () => {
        await deleteProject(id)
        goTo('projects')
      }, 'The project could not be deleted.')
    }
  }

  return (
    <main>
      <ProjectView
        project={project.data}
        photosUrl={`${url}/photos`}
        photoActions={(photoId) => (
          <button
            type="button"
            className="link"
            onClick={() =>
              window.confirm('Delete this photo?') &&
              attempt(async () => {
                await deletePhoto(id, photoId)
                reload()
              }, 'The photo could not be deleted.')
            }
          >
            Delete photo
          </button>
        )}
      />

      <p className="problem" role="alert">
        {problem}
      </p>
      <div className="actions">
        <label className="secondary">
          {uploading ? 'Adding…' : 'Add photos'}
          <input type="file" accept="image/jpeg,image/png" multiple disabled={uploading} onChange={upload} />
        </label>
        <a className="secondary" href={`#projects/${id}/edit`}>
          Edit
        </a>
        <button type="button" className="secondary" onClick={remove}>
          Delete project
        </button>
      </div>

      <ShareLink projectId={id} token={project.data.shareToken} onChange={reload} />
    </main>
  )
}
