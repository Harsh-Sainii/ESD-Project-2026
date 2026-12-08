// One progress bar per specialisation: credits vs the threshold (must be > required).
export default function CreditBars({ credits }) {
  return (
    <div className="bars">
      {credits.map((c) => {
        const max = Math.max(c.creditsRequired + 8, c.credits)
        const pct = Math.min(100, (c.credits / max) * 100)
        const thresholdPct = (c.creditsRequired / max) * 100
        return (
          <div key={c.specialisationId} className="bar-row">
            <div className="bar-label">
              <span>{c.name}</span>
              <span className={c.earned ? 'ok' : 'muted'}>
                {c.credits} cr {c.earned ? '✓ earned' : `(needs > ${c.creditsRequired})`}
              </span>
            </div>
            <div className="bar">
              <div className={`bar-fill ${c.earned ? 'bar-earned' : ''}`} style={{ width: `${pct}%` }} />
              <div className="bar-threshold" style={{ left: `${thresholdPct}%` }} title={`${c.creditsRequired} credits`} />
            </div>
          </div>
        )
      })}
    </div>
  )
}
