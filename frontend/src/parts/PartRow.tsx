import type { PartLabel } from './api'
import { QuantityCounter } from './QuantityCounter'

type Props = {
  part: PartLabel
  /** Undefined when the part is not ticked. */
  quantity: number | undefined
  /** Called with 0 when the part is unticked. */
  onChange: (part: PartLabel, quantity: number) => void
}

export function PartRow({ part, quantity, onChange }: Props) {
  const owned = quantity !== undefined
  return (
    <li className={owned ? 'part owned' : 'part'}>
      <label>
        <input type="checkbox" checked={owned} onChange={() => onChange(part, owned ? 0 : 1)} />
        <span>
          <span className="part-name">{part.name}</span>
          <span className="part-note">{part.description || part.category}</span>
        </span>
      </label>
      {owned && (
        <QuantityCounter partName={part.name} value={quantity} onChange={(value) => onChange(part, value)} />
      )}
    </li>
  )
}
