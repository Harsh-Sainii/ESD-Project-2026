import { useEffect, useState } from 'react'
import { api } from './api/client.js'
import Header from './components/Header.jsx'
import LoginPage from './pages/LoginPage.jsx'
import AdminDashboard from './pages/AdminDashboard.jsx'
import StudentPage from './pages/StudentPage.jsx'

// Decides which page to show based on GET /api/me:
//   401   -> login page
//   ADMIN -> admin dashboard
//   USER  -> student's own specialisation
export default function App() {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [loginError, setLoginError] = useState(null)

  useEffect(() => {
    // The backend redirects to /login?error=... when Google login is rejected
    const params = new URLSearchParams(window.location.search)
    if (params.get('error')) {
      setLoginError(params.get('error'))
      window.history.replaceState({}, '', '/')
    }

    api.me()
      .then(setUser)
      .catch((err) => {
        if (err.status !== 401) setLoginError(err.message)
        setUser(null)
      })
      .finally(() => setLoading(false))
  }, [])

  async function handleLogout() {
    try {
      await api.logout()
    } finally {
      setUser(null)
    }
  }

  if (loading) return <div className="center muted">Loading…</div>
  if (!user) return <LoginPage error={loginError} />

  return (
    <>
      <Header user={user} onLogout={handleLogout} />
      <main className="container">
        {user.role === 'ADMIN' && <AdminDashboard />}
        {user.role === 'USER' && <StudentPage />}
        {user.role !== 'ADMIN' && user.role !== 'USER' && (
          <div className="alert error">Your account has no role in this module.</div>
        )}
      </main>
    </>
  )
}
