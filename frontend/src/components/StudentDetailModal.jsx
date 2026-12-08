import { useEffect, useState } from 'react'
import { api } from '../api/client.js'
import CreditBars from './CreditBars.jsx'
import CourseTable from './CourseTable.jsx'

export default function StudentDetailModal({ studentId, onClose }) {
  const [detail, setDetail] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    api.studentDetail(studentId).then(setDetail).catch((e) => setError(e.message))
  }, [studentId])

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal card" onClick={(e) => e.stopPropagation()}>
        <button className="modal-close" onClick={onClose} aria-label="Close">×</button>
        {error && <div className="alert error">{error}</div>}
        {!detail && !error && <p className="muted">Loading…</p>}
        {detail && (
          <>
            <h2>{detail.summary.name}</h2>
            <p className="muted">
              {detail.summary.rollNumber} · {detail.summary.domainName} · {detail.summary.totalCredits} credits selected
            </p>
            <h3>Credits per specialisation</h3>
            <CreditBars credits={detail.summary.credits} />
            <h3>Selected courses</h3>
            <CourseTable courses={detail.courses} />
          </>
        )}
      </div>
    </div>
  )
}
