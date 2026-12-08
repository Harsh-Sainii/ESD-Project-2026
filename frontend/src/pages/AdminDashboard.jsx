import { useCallback, useEffect, useState } from 'react'
import { api } from '../api/client.js'
import StudentDetailModal from '../components/StudentDetailModal.jsx'

const EMPTY_FILTERS = { domainId: '', specialisationId: '', status: 'ALL', search: '' }
const SEARCH_PATTERN = /^[A-Za-z0-9@. _-]*$/

// Admin department employee: specialisation of all students, with filters.
export default function AdminDashboard() {
  const [domains, setDomains] = useState([])
  const [specs, setSpecs] = useState([])
  const [filters, setFilters] = useState(EMPTY_FILTERS)
  const [applied, setApplied] = useState(EMPTY_FILTERS)
  const [report, setReport] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [notice, setNotice] = useState(null)
  const [computing, setComputing] = useState(false)
  const [selectedStudent, setSelectedStudent] = useState(null)

  // dropdown data
  useEffect(() => {
    Promise.all([api.domains(), api.specialisations()])
      .then(([d, s]) => {
        setDomains(d)
        setSpecs(s)
      })
      .catch((e) => setError(e.message))
  }, [])

  const loadReport = useCallback((f) => {
    setLoading(true)
    setError(null)
    api.report(f)
      .then(setReport)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    loadReport(applied)
  }, [applied, loadReport])

  function update(field, value) {
    setFilters((prev) => ({ ...prev, [field]: value }))
  }

  function applyFilters(e) {
    e.preventDefault()
    // client-side check gives instant feedback; the backend validates again
    if (!SEARCH_PATTERN.test(filters.search) || filters.search.length > 50) {
      setError('Search may only contain letters, digits, spaces and @ . _ - (max 50 characters)')
      return
    }
    setApplied({ ...filters })
  }

  function resetFilters() {
    setFilters(EMPTY_FILTERS)
    setApplied(EMPTY_FILTERS)
  }

  async function computeAndSave() {
    setComputing(true)
    setError(null)
    setNotice(null)
    try {
      const r = await api.computeAndSave()
      setNotice(
        `Computed for ${r.studentsProcessed} students: ${r.specialisationAssigned} assigned a specialisation, ` +
        `${r.noSpecialisation} without one. Saved to the database.`,
      )
      loadReport(applied)
    } catch (e) {
      setError(e.message)
    } finally {
      setComputing(false)
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Student Specialisations</h1>
          <p className="muted">
            A student earns a specialisation when the credits of their selected courses in it are
            <strong> greater than 20</strong>.
          </p>
        </div>
        <button className="btn btn-primary" onClick={computeAndSave} disabled={computing}>
          {computing ? 'Computing…' : 'Compute & Save'}
        </button>
      </div>

      {notice && <div className="alert success">{notice}</div>}
      {error && <div className="alert error">{error}</div>}

      {/* ---------- Filters ---------- */}
      <form className="card filters" onSubmit={applyFilters}>
        <label>
          Domain
          <select value={filters.domainId} onChange={(e) => update('domainId', e.target.value)}>
            <option value="">All domains</option>
            {domains.map((d) => (
              <option key={d.domainId} value={d.domainId}>{d.displayName}</option>
            ))}
          </select>
        </label>
        <label>
          Specialisation
          <select value={filters.specialisationId} onChange={(e) => update('specialisationId', e.target.value)}>
            <option value="">Any</option>
            {specs.map((s) => (
              <option key={s.specialisationId} value={s.specialisationId}>{s.name}</option>
            ))}
          </select>
        </label>
        <label>
          Status
          <select value={filters.status} onChange={(e) => update('status', e.target.value)}>
            <option value="ALL">All students</option>
            <option value="SPECIALISED">Specialised</option>
            <option value="NOT_SPECIALISED">Not specialised</option>
          </select>
        </label>
        <label className="grow">
          Search
          <input
            type="text"
            placeholder="Roll number, name or email"
            value={filters.search}
            maxLength={60}
            onChange={(e) => update('search', e.target.value)}
          />
        </label>
        <div className="filter-actions">
          <button type="submit" className="btn btn-primary">Apply</button>
          <button type="button" className="btn btn-ghost" onClick={resetFilters}>Reset</button>
        </div>
      </form>

      {/* ---------- Summary ---------- */}
      {report && (
        <div className="stats">
          <div className="stat card">
            <div className="stat-value">{report.totalStudents}</div>
            <div className="muted small">Students</div>
          </div>
          <div className="stat card">
            <div className="stat-value">{report.specialisedStudents}</div>
            <div className="muted small">Specialised</div>
          </div>
          {Object.entries(report.countBySpecialisation).map(([name, count]) => (
            <div key={name} className="stat card">
              <div className="stat-value">{count}</div>
              <div className="muted small">{name}</div>
            </div>
          ))}
        </div>
      )}

      {/* ---------- Table ---------- */}
      <div className="card">
        {loading && <p className="muted">Loading…</p>}
        {!loading && report && report.students.length === 0 && (
          <p className="muted">No students match these filters.</p>
        )}
        {!loading && report && report.students.length > 0 && (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Roll No</th>
                  <th>Name</th>
                  <th>Domain</th>
                  {specs.map((s) => (
                    <th key={s.specialisationId} className="num" title={s.name}>{s.code}</th>
                  ))}
                  <th className="num">Total</th>
                  <th>Specialisation</th>
                  <th>Saved in DB</th>
                </tr>
              </thead>
              <tbody>
                {report.students.map((st) => (
                  <tr key={st.studentId} className="clickable" onClick={() => setSelectedStudent(st.studentId)}>
                    <td className="mono">{st.rollNumber}</td>
                    <td>{st.name}</td>
                    <td>{st.domainName}</td>
                    {st.credits.map((c) => (
                      <td key={c.specialisationId} className={`num ${c.earned ? 'cell-earned' : ''}`}>
                        {c.credits}
                      </td>
                    ))}
                    <td className="num">{st.totalCredits}</td>
                    <td>
                      {st.earnedSpecialisations.length === 0
                        ? <span className="muted">None</span>
                        : st.earnedSpecialisations.map((n) => <span key={n} className="chip chip-ok">{n}</span>)}
                    </td>
                    <td className="muted">{st.savedSpecialisation ?? '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <p className="muted small">Click a student to see the course-wise breakdown. Green cells are credits above the threshold.</p>
      </div>

      {selectedStudent && (
        <StudentDetailModal studentId={selectedStudent} onClose={() => setSelectedStudent(null)} />
      )}
    </>
  )
}
