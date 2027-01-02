import { LoadMessage } from '../LoadMessage'
import { useLoad } from '../useLoad'
import type { ProjectSummary } from './api'

export function PortfolioPage() {
  const [projects] = useLoad<ProjectSummary[]>('/api/my/projects')

  return (
    <main>
      <div className="title-row">
        <h1>Your projects</h1>
        <a className="primary" href="#projects/new">
          Add a project
        </a>
      </div>
      {projects.status !== 'done' ? (
        <LoadMessage state={projects} />
      ) : projects.data.length === 0 ? (
        <p className="message">Nothing here yet. Add something you have built.</p>
      ) : (
        <div className="cards">
          {projects.data.map((project) => (
            <a key={project.id} className="card" href={`#projects/${project.id}`}>
              {project.coverPhotoId !== null && (
                <img src={`/api/my/projects/${project.id}/photos/${project.coverPhotoId}`} alt="" loading="lazy" />
              )}
              <span className="part-name">{project.title}</span>
              <span className="part-note clamp">{project.description}</span>
              {project.shared && <span className="tag">Shared by link</span>}
            </a>
          ))}
        </div>
      )}
    </main>
  )
}
