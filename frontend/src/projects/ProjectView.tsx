import type { ReactNode } from 'react'
import type { SharedProject } from './api'

type Props = {
  project: SharedProject
  /** Where this viewer may load the photos from. */
  photosUrl: string
  /** Buttons under each photo, for the owner. */
  photoActions?: (photoId: number) => ReactNode
}

/** A project as the owner and people with the link see it. */
export function ProjectView({ project, photosUrl, photoActions }: Props) {
  return (
    <>
      <h1>{project.title}</h1>
      {project.description && <p className="description">{project.description}</p>}

      {project.photoIds.length > 0 && (
        <div className="photos">
          {project.photoIds.map((photoId, index) => (
            <figure key={photoId}>
              <img src={`${photosUrl}/${photoId}`} alt={`${project.title}, photo ${index + 1}`} />
              {photoActions?.(photoId)}
            </figure>
          ))}
        </div>
      )}

      {project.parts.length > 0 && (
        <>
          <h2>Parts used</h2>
          <ul>
            {project.parts.map((part) => (
              <li key={part.partId} className="row">
                <span className="part-name">{part.name}</span>
                <span className="amount">× {part.quantity}</span>
              </li>
            ))}
          </ul>
        </>
      )}
    </>
  )
}
