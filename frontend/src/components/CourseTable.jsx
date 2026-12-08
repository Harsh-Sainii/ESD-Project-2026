export default function CourseTable({ courses }) {
  if (courses.length === 0) {
    return <p className="muted">No courses selected yet.</p>
  }
  return (
    <table className="table compact">
      <thead>
        <tr>
          <th>Code</th>
          <th>Course</th>
          <th className="num">Credits</th>
          <th>Counts towards</th>
        </tr>
      </thead>
      <tbody>
        {courses.map((c) => (
          <tr key={c.courseCode}>
            <td className="mono">{c.courseCode}</td>
            <td>{c.name}</td>
            <td className="num">{c.credits}</td>
            <td>
              {c.specialisationCodes.length === 0
                ? <span className="muted">—</span>
                : c.specialisationCodes.map((code) => <span key={code} className="chip">{code}</span>)}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
