import { useEffect, useState } from 'react'
import { api } from '../api/client.js'
import CreditBars from '../components/CreditBars.jsx'
import CourseTable from '../components/CourseTable.jsx'

// Normal user (student): shows ONLY their own specialisation.
export default function StudentPage() {
  const [detail, setDetail] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    api.mySpecialisation().then(setDetail).catch((e) => setError(e.message))
  }, [])

  if (error) return <div className="alert error">{error}</div>
  if (!detail) return <p className="muted">Loading…</p>

  const s = detail.summary
  return (
    <>
      <div className="page-head">
        <div>
          <h1>My Specialisation</h1>
          <p className="muted">{s.name} · {s.rollNumber} · {s.domainName}</p>
        </div>
      </div>

      <div className="card highlight">
        {s.earnedSpecialisations.length > 0 ? (
          <>
            <div className="muted small">You are specialised in</div>
            <div className="big-text">{s.earnedSpecialisations.join(', ')}</div>
          </>
        ) : (
          <>
            <div className="big-text">No specialisation yet</div>
            <div className="muted">
              You need more than {s.credits[0]?.creditsRequired ?? 20} credits of courses in one specialisation.
            </div>
          </>
        )}
        <div className="muted small">Total credits selected: {s.totalCredits}</div>
      </div>

      <div className="grid-2">
        <div className="card">
          <h3>Credits per specialisation</h3>
          <CreditBars credits={s.credits} />
        </div>
        <div className="card">
          <h3>My courses</h3>
          <CourseTable courses={detail.courses} />
        </div>
      </div>
    </>
  )
}
