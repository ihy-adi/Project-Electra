import { LoadMessage } from '../LoadMessage'
import { useLoad } from '../useLoad'
import type { BuildableProject } from './api'

function ProjectList({ projects }: { projects: BuildableProject[] }) {
  return (
    <ul>
      {projects.map((project) => (
        <li key={project.id} className="row">
          <span>
            <span className="part-name">
              {project.mine ? <a href={`#projects/${project.id}`}>{project.title}</a> : project.title}
            </span>
            <span className="part-note">{project.description}</span>
            {project.missing.length > 0 && (
              <span className="missing">
                You need:{' '}
                {project.missing.map((part) => `${part.needed - part.owned} × ${part.name}`).join(', ')}
              </span>
            )}
          </span>
        </li>
      ))}
    </ul>
  )
}

export function NextPage() {
  const [projects] = useLoad<BuildableProject[]>('/api/my/buildable')
  if (projects.status !== 'done') {
    return (
      <main>
        <h1>What should I build next?</h1>
        <LoadMessage state={projects} />
      </main>
    )
  }

  const ready = projects.data.filter((project) => project.missing.length === 0)
  const nearly = projects.data.filter((project) => project.missing.length > 0)
  return (
    <main>
      <h1>What should I build next?</h1>
      <p className="message">
        Compared with <a href="#parts">your parts</a>. Most projects also need a breadboard and jumper wires.
      </p>
      <h2>You have everything</h2>
      {ready.length > 0 ? (
        <ProjectList projects={ready} />
      ) : (
        <p className="message">Nothing yet. Tick more of your parts to see projects here.</p>
      )}
      {nearly.length > 0 && (
        <>
          <h2>One or two kinds of part short</h2>
          <ProjectList projects={nearly} />
        </>
      )}
    </main>
  )
}
