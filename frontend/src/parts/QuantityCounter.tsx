import { useState } from 'react'

const MAX = 999

type Props = { partName: string; value: number; onChange: (value: number) => void }

export function QuantityCounter({ partName, value, onChange }: Props) {
  // What is being typed, which may be empty for a moment. Null means: show the real value.
  const [draft, setDraft] = useState<string | null>(null)

  function type(text: string) {
    const digits = text.replace(/\D/g, '').slice(0, 3)
    setDraft(digits)
    if (Number(digits) >= 1) {
      onChange(Number(digits))
    }
  }

  return (
    <div className="counter" role="group" aria-label={`How many: ${partName}`}>
      <button type="button" aria-label="One less" disabled={value <= 1} onClick={() => onChange(value - 1)}>
        −
      </button>
      <input
        inputMode="numeric"
        aria-label={`Quantity of ${partName}`}
        value={draft ?? value}
        onChange={(event) => type(event.target.value)}
        onBlur={() => setDraft(null)}
      />
      <button type="button" aria-label="One more" disabled={value >= MAX} onClick={() => onChange(value + 1)}>
        +
      </button>
    </div>
  )
}
