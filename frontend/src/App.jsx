import { useState } from 'react'
import AuthScreen from './components/AuthScreen'
import TopBar from './components/TopBar'
import Dashboard from './components/Dashboard'
import Projects from './components/Projects'
import Issues from './components/Issues'

function readUser() {
  try { return JSON.parse(localStorage.getItem('devtrack_user')) } catch { return null }
}

export default function App() {
  const [user, setUser] = useState(readUser())
  const [active, setActive] = useState('dashboard')
  const [refreshKey, setRefreshKey] = useState(0)

  const authenticated = data => {
    localStorage.setItem('devtrack_token', data.token)
    const u = { userId:data.userId, name:data.name, email:data.email, role:data.role }
    localStorage.setItem('devtrack_user', JSON.stringify(u))
    setUser(u)
  }
  const logout = () => {
    localStorage.removeItem('devtrack_token'); localStorage.removeItem('devtrack_user'); setUser(null)
  }
  if (!user) return <AuthScreen onAuthenticated={authenticated} />

  return <div>
    <TopBar user={user} active={active} setActive={setActive} onLogout={logout} />
    <main className="shell">
      {active==='dashboard' && <Dashboard refreshKey={refreshKey} />}
      {active==='issues' && <Issues user={user} onChanged={()=>setRefreshKey(x=>x+1)} />}
      {active==='projects' && <Projects user={user} onChanged={()=>setRefreshKey(x=>x+1)} />}
    </main>
  </div>
}
