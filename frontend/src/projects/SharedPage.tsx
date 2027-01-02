import { LoadMessage } from '../LoadMessage'
import { useLoad } from '../useLoad'
import type { SharedProject } from './api'
import { ProjectView } from './ProjectView'

/** What people with a link see. Works without an account. */
export function SharedPage({ token }: { token: string }) {
  const url = `/api/shared/${encodeURIComponent(token)}`
  const [project] = useLoad<SharedProject>(url)

  return (
    <main>
      <meta name="robots" content="noindex" />
      {project.status === 'done' ? (
        <ProjectView project={project.data} photosUrl={`${url}/photos`} />
      ) : (
        <LoadMessage state={project} notFound="This link does not work. It may have been switched off." />
      )}
    </main>
  )
}
