import { useState, type FormEvent } from 'react'
import { explain } from '../http'
import { LoadMessage } from '../LoadMessage'
import type { PartLabel, PartQuantity } from '../parts/api'
import { PartRow } from '../parts/PartRow'
import { PartSearch } from '../parts/PartSearch'
import { useLoad } from '../useLoad'
import { goTo } from '../useRoute'
import { saveProject, type Project } from './api'

export function EditProjectPage({ id }: { id: number }) {
  const [project] = useLoad<Project>(`/api/my/projects/${id}`)
  return project.status === 'done' ? (
    <ProjectEditor project={project.data} />
  ) : (
    <main>
      <LoadMessage state={project} notFound="There is no such project." />
    </main>
  )
}

/** Without a project, it creates a new one. */
export function ProjectEditor({ project }: { project?: Project }) {
  const [title, setTitle] = useState(project?.title ?? '')
  const [description, setDescription] = useState(project?.description ?? '')
  const [parts, setParts] = useState<ReadonlyMap<number, PartQuantity>>(
    new Map(
      project?.parts.map((used) => [
        used.partId,
        { part: { id: used.partId, name: used.name }, quantity: used.quantity },
      ]),
    ),
  )
  const [busy, setBusy] = useState(false)
  const [problem, setProblem] = useState('')

  function setQuantity(part: PartLabel, quantity: number) {
    const next = new Map(parts)
    if (quantity > 0) next.set(part.id, { part, quantity })
    else next.delete(part.id)
    setParts(next)
  }

  async function submit(event: FormEvent) {
    event.preventDefault()
    setBusy(true)
    setProblem('')
    try {
      const id = await saveProject(project?.id ?? null, {
        title,
        description,
        parts: [...parts.values()].map(({ part, quantity }) => ({ partId: part.id, quantity })),
      })
      goTo(`projects/${id}`)
    } catch (error) {
      setProblem(explain(error, 'The project could not be saved. Please try again.'))
      setBusy(false)
    }
  }

  return (
    <main>
      <h1>{project ? 'Edit project' : 'Add a project'}</h1>
      <form id="project" onSubmit={submit}>
        <label className="field">
          <span>Title</span>
          <input required maxLength={100} value={title} onChange={(event) => setTitle(event.target.value)} />
        </label>
        <label className="field">
          <span>What is it, and how did it go?</span>
          <textarea
            rows={6}
            maxLength={5000}
            value={description}
            onChange={(event) => setDescription(event.target.value)}
          />
        </label>
      </form>

      <h2>Parts used ({parts.size})</h2>
      {parts.size > 0 && (
        <ul className="chosen">
          {[...parts.values()].map(({ part, quantity }) => (
            <PartRow key={part.id} part={part} quantity={quantity} onChange={setQuantity} />
          ))}
        </ul>
      )}
      <PartSearch quantities={parts} onChange={setQuantity} />

      <p className="problem" role="alert">
        {problem}
      </p>
      <div className="actions">
        <button type="submit" form="project" className="primary" disabled={busy || title.trim() === ''}>
          Save project
        </button>
        <a className="secondary" href={project ? `#projects/${project.id}` : '#projects'}>
          Cancel
        </a>
      </div>
      {!project && <p className="message">You can add photos after saving.</p>}
    </main>
  )
}
