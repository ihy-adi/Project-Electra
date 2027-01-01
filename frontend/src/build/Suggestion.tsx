import type { BuildSuggestion } from './api'

export function Suggestion({ suggestion }: { suggestion: BuildSuggestion }) {
  return (
    <>
      <p>{suggestion.explanation}</p>

      <h2>Based on</h2>
      <ul>
        {suggestion.projects.map((project) => (
          <li key={project.id} className="row">
            <span>
              <span className="part-name">{project.title}</span>
              <span className="part-note">{project.description}</span>
            </span>
          </li>
        ))}
      </ul>

      <h2>Parts you need</h2>
      <ul>
        {suggestion.parts.map((part, index) => (
          <li key={index} className="row">
            <span>
              <span className="part-name">{part.name}</span>
              {part.partId === null && <span className="part-note">Not in our catalogue</span>}
            </span>
            <span className="amount">× {part.quantity}</span>
          </li>
        ))}
      </ul>
      <p className="message">
        You will probably also need a breadboard and jumper wires. An AI wrote this suggestion, so check the
        parts before you buy or connect anything.
      </p>
    </>
  )
}
