export default function Header({ user, onLogout }) {
  return (
    <header className="header">
      <div className="brand">
        <span className="logo">ERP</span>
        <div>
          <div className="brand-title">Academic ERP</div>
          <div className="brand-sub">Student Specialisation</div>
        </div>
      </div>
      <div className="user">
        {user.picture && <img src={user.picture} alt="" className="avatar" referrerPolicy="no-referrer" />}
        <div className="user-text">
          <div>{user.name || user.email}</div>
          <div className="muted small">{user.email}</div>
        </div>
        <span className={`badge ${user.role === 'ADMIN' ? 'badge-admin' : 'badge-user'}`}>
          {user.role === 'ADMIN' ? 'Admin' : 'Student'}
        </span>
        <button className="btn btn-ghost" onClick={onLogout}>Logout</button>
      </div>
    </header>
  )
}
